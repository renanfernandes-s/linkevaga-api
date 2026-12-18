package br.com.linkevaga.service;

import br.com.linkevaga.domain.entity.*;
import br.com.linkevaga.dto.*;
import br.com.linkevaga.repository.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class ProfessionalAdminService {

    private final ProfessionalRepository professionalRepository;
    private final ServiceItemRepository serviceItemRepository;
    private final WorkingHourRepository workingHourRepository;
    private final TimeBlockRepository timeBlockRepository;

    public ProfessionalAdminService(
        ProfessionalRepository professionalRepository,
        ServiceItemRepository serviceItemRepository,
        WorkingHourRepository workingHourRepository,
        TimeBlockRepository timeBlockRepository
    ) {
        this.professionalRepository = professionalRepository;
        this.serviceItemRepository = serviceItemRepository;
        this.workingHourRepository = workingHourRepository;
        this.timeBlockRepository = timeBlockRepository;
    }

    private Professional getProfessional(String slug) {
        return professionalRepository.findBySlug(slug)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Profissional não encontrada"));
    }

    // --- SERVIÇOS ---

    @Transactional(readOnly = true)
    public List<ServiceItemResponse> listAllServices(String slug) {
        Professional prof = getProfessional(slug);
        return serviceItemRepository.findByProfessionalIdOrderByActiveDescCategoryAscNameAsc(prof.getId())
            .stream()
            .map(s -> new ServiceItemResponse(s.getId(), s.getCategory(), s.getName(), s.getDescription(), s.getDurationMinutes(), s.getPriceCents()))
            .toList();
    }

    @Transactional
    public ServiceItemResponse createService(String slug, ServiceItemRequest req) {
        Professional prof = getProfessional(slug);

        ServiceItem item = new ServiceItem();
        item.setProfessional(prof);
        item.setCategory(req.category().trim());
        item.setName(req.name().trim());
        item.setDescription(req.description());
        item.setDurationMinutes(req.durationMinutes());
        item.setPriceCents(req.priceCents());
        item.setActive(req.active() != null ? req.active() : true);

        ServiceItem saved = serviceItemRepository.save(item);
        return new ServiceItemResponse(saved.getId(), saved.getCategory(), saved.getName(), saved.getDescription(), saved.getDurationMinutes(), saved.getPriceCents());
    }

    @Transactional
    public ServiceItemResponse updateService(String slug, UUID serviceId, ServiceItemRequest req) {
        Professional prof = getProfessional(slug);
        ServiceItem item = serviceItemRepository.findById(serviceId)
            .filter(s -> s.getProfessional().getId().equals(prof.getId()))
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Serviço não encontrado"));

        item.setCategory(req.category().trim());
        item.setName(req.name().trim());
        item.setDescription(req.description());
        item.setDurationMinutes(req.durationMinutes());
        item.setPriceCents(req.priceCents());
        if (req.active() != null) {
            item.setActive(req.active());
        }

        ServiceItem saved = serviceItemRepository.save(item);
        return new ServiceItemResponse(saved.getId(), saved.getCategory(), saved.getName(), saved.getDescription(), saved.getDurationMinutes(), saved.getPriceCents());
    }

    @Transactional
    public void deactivateService(String slug, UUID serviceId) {
        Professional prof = getProfessional(slug);
        ServiceItem item = serviceItemRepository.findById(serviceId)
            .filter(s -> s.getProfessional().getId().equals(prof.getId()))
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Serviço não encontrado"));

        item.setActive(false);
        serviceItemRepository.save(item);
    }

    // --- DIAS E HORÁRIOS DE FUNCIONAMENTO (BATCH) ---

    @Transactional(readOnly = true)
    public List<WorkingHourDto> getWorkingHours(String slug) {
        Professional prof = getProfessional(slug);
        return workingHourRepository.findByProfessionalIdOrderByDayOfWeekAsc(prof.getId())
            .stream()
            .map(wh -> new WorkingHourDto(wh.getDayOfWeek(), wh.getStartTime(), wh.getEndTime(), wh.getBreakStart(), wh.getBreakEnd(), wh.getActive()))
            .toList();
    }

    @Transactional
    public List<WorkingHourDto> saveWorkingHoursBatch(String slug, List<WorkingHourDto> hours) {
        Professional prof = getProfessional(slug);

        Map<Short, WorkingHour> existingMap = workingHourRepository.findByProfessionalIdOrderByDayOfWeekAsc(prof.getId())
            .stream()
            .collect(Collectors.toMap(WorkingHour::getDayOfWeek, Function.identity()));

        List<WorkingHour> toSave = hours.stream().map(dto -> {
            if (!dto.startTime().isBefore(dto.endTime())) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Horário inicial deve ser menor que o final.");
            }
            if ((dto.breakStart() != null && dto.breakEnd() == null) || (dto.breakStart() == null && dto.breakEnd() != null)) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Preencha início e fim da pausa.");
            }
            WorkingHour wh = existingMap.getOrDefault(dto.dayOfWeek(), new WorkingHour());
            wh.setProfessional(prof);
            wh.setDayOfWeek(dto.dayOfWeek());
            wh.setStartTime(dto.startTime());
            wh.setEndTime(dto.endTime());
            wh.setBreakStart(dto.breakStart());
            wh.setBreakEnd(dto.breakEnd());
            wh.setActive(dto.active());
            return wh;
        }).toList();

        return workingHourRepository.saveAll(toSave).stream()
            .map(wh -> new WorkingHourDto(wh.getDayOfWeek(), wh.getStartTime(), wh.getEndTime(), wh.getBreakStart(), wh.getBreakEnd(), wh.getActive()))
            .toList();
    }

    // --- BLOQUEIOS DE AGENDA (FOLGAS / FERIADOS) ---

    @Transactional(readOnly = true)
    public List<TimeBlockResponse> listUpcomingBlocks(String slug) {
        Professional prof = getProfessional(slug);
        return timeBlockRepository.findByProfessionalIdAndBlockDateGreaterThanEqualOrderByBlockDateAsc(prof.getId(), LocalDate.now())
            .stream()
            .map(b -> new TimeBlockResponse(b.getId(), b.getBlockDate(), b.getStartTime(), b.getEndTime(), b.getReason()))
            .toList();
    }

    @Transactional
    public TimeBlockResponse createBlock(String slug, TimeBlockRequest req) {
        Professional prof = getProfessional(slug);
        TimeBlock block = new TimeBlock();
        block.setProfessional(prof);
        block.setBlockDate(req.blockDate());
        block.setStartTime(req.startTime());
        block.setEndTime(req.endTime());
        block.setReason(req.reason());

        TimeBlock saved = timeBlockRepository.save(block);
        return new TimeBlockResponse(saved.getId(), saved.getBlockDate(), saved.getStartTime(), saved.getEndTime(), saved.getReason());
    }

    @Transactional
    public void deleteBlock(String slug, UUID blockId) {
        Professional prof = getProfessional(slug);
        TimeBlock block = timeBlockRepository.findById(blockId)
            .filter(b -> b.getProfessional().getId().equals(prof.getId()))
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Bloqueio não encontrado"));
        timeBlockRepository.delete(block);
    }
}
