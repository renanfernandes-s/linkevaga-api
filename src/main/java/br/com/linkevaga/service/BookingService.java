package br.com.linkevaga.service;

import br.com.linkevaga.domain.entity.*;
import br.com.linkevaga.domain.enums.AppointmentStatus;
import br.com.linkevaga.dto.*;
import br.com.linkevaga.repository.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class BookingService {

    private static final int SLOT_STEP_MINUTES = 30;

    private final ProfessionalRepository professionalRepository;
    private final ServiceItemRepository serviceItemRepository;
    private final WorkingHourRepository workingHourRepository;
    private final TimeBlockRepository timeBlockRepository;
    private final AppointmentRepository appointmentRepository;

    public BookingService(
            ProfessionalRepository professionalRepository,
            ServiceItemRepository serviceItemRepository,
            WorkingHourRepository workingHourRepository,
            TimeBlockRepository timeBlockRepository,
            AppointmentRepository appointmentRepository) {
        this.professionalRepository = professionalRepository;
        this.serviceItemRepository = serviceItemRepository;
        this.workingHourRepository = workingHourRepository;
        this.timeBlockRepository = timeBlockRepository;
        this.appointmentRepository = appointmentRepository;
    }

    @Transactional(readOnly = true)
    public ProfessionalProfileResponse getPublicProfile(String slug) {
        Professional prof = professionalRepository.findBySlug(slug)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Profissional não encontrada"));

        List<ServiceItemResponse> services = serviceItemRepository
                .findByProfessionalIdAndActiveTrueOrderByPriceCentsAsc(prof.getId())
                .stream()
                .map(s -> new ServiceItemResponse(s.getId(), s.getCategory(), s.getName(), s.getDescription(),
                        s.getDurationMinutes(), s.getPriceCents()))
                .toList();

        return new ProfessionalProfileResponse(
                prof.getId(), prof.getName(), prof.getSlug(), prof.getRoleTitle(),
                prof.getBio(), prof.getAvatarUrl(), prof.getPhone(), services);
    }

    @Transactional(readOnly = true)
    public List<LocalTime> getAvailableSlots(String slug, LocalDate date, UUID serviceId) {
        if (date.isBefore(LocalDate.now())) {
            return List.of();
        }

        Professional prof = professionalRepository.findBySlug(slug)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Profissional não encontrada"));

        ServiceItem service = serviceItemRepository.findById(serviceId)
                .filter(s -> s.getProfessional().getId().equals(prof.getId()) && s.getActive())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Serviço não encontrado"));

        short dayOfWeek = (short) (date.getDayOfWeek().getValue() % 7);

        WorkingHour wh = workingHourRepository
                .findByProfessionalIdAndDayOfWeekAndActiveTrue(prof.getId(), dayOfWeek)
                .orElse(null);

        if (wh == null) {
            return List.of();
        }

        List<TimeBlock> blocks = timeBlockRepository.findByProfessionalIdAndBlockDate(prof.getId(), date);
        boolean fullDayBlocked = blocks.stream().anyMatch(b -> b.getStartTime() == null || b.getEndTime() == null);
        if (fullDayBlocked) {
            return List.of();
        }

        List<Appointment> existingAppointments = appointmentRepository
                .findByProfessionalIdAndAppointmentDateAndStatusNotOrderByStartTimeAsc(
                        prof.getId(), date, AppointmentStatus.CANCELLED);

        List<LocalTime> availableSlots = new ArrayList<>();
        LocalTime cursor = wh.getStartTime();
        int duration = service.getDurationMinutes();
        LocalTime nowTime = LocalTime.now();

        while (!cursor.plusMinutes(duration).isAfter(wh.getEndTime())) {
            LocalTime slotStart = cursor;
            LocalTime slotEnd = slotStart.plusMinutes(duration);

            boolean isPastToday = date.equals(LocalDate.now()) && !slotStart.isAfter(nowTime);
            boolean overlapsBreak = wh.getBreakStart() != null && wh.getBreakEnd() != null
                    && overlaps(slotStart, slotEnd, wh.getBreakStart(), wh.getBreakEnd());
            boolean overlapsBlock = blocks.stream()
                    .anyMatch(b -> overlaps(slotStart, slotEnd, b.getStartTime(), b.getEndTime()));
            boolean overlapsAppointment = existingAppointments.stream()
                    .anyMatch(a -> overlaps(slotStart, slotEnd, a.getStartTime(), a.getEndTime()));

            if (!isPastToday && !overlapsBreak && !overlapsBlock && !overlapsAppointment) {
                availableSlots.add(slotStart);
            }

            cursor = cursor.plusMinutes(SLOT_STEP_MINUTES);
        }

        return availableSlots;
    }

    @Transactional
    public AppointmentResponse createAppointment(String slug, CreateAppointmentRequest req) {
        Professional prof = professionalRepository.findBySlug(slug)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Profissional não encontrada"));

        ServiceItem service = serviceItemRepository.findById(req.serviceId())
                .filter(s -> s.getProfessional().getId().equals(prof.getId()) && s.getActive())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Serviço inválido"));

        List<LocalTime> validSlots = getAvailableSlots(slug, req.appointmentDate(), service.getId());
        if (!validSlots.contains(req.startTime())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Este horário não está mais disponível.");
        }

        Appointment appointment = new Appointment();
        appointment.setProfessional(prof);
        appointment.setService(service);
        appointment.setClientName(req.clientName().trim());
        appointment.setClientPhone(req.clientPhone().trim());
        appointment.setAppointmentDate(req.appointmentDate());
        appointment.setStartTime(req.startTime());
        appointment.setEndTime(req.startTime().plusMinutes(service.getDurationMinutes()));
        appointment.setStatus(AppointmentStatus.CONFIRMED);
        appointment.setNotes(req.notes());

        Appointment saved = appointmentRepository.save(appointment);

        return new AppointmentResponse(
                saved.getId(), service.getName(), service.getPriceCents(),
                saved.getClientName(), saved.getClientPhone(),
                saved.getAppointmentDate(), saved.getStartTime(), saved.getEndTime(),
                saved.getStatus(), saved.getNotes());
    }

    private boolean overlaps(LocalTime startA, LocalTime endA, LocalTime startB, LocalTime endB) {
        return startA.isBefore(endB) && endA.isAfter(startB);
    }
}
