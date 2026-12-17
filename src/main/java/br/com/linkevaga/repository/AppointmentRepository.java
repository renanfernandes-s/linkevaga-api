package br.com.linkevaga.repository;

import br.com.linkevaga.domain.entity.Appointment;
import br.com.linkevaga.domain.enums.AppointmentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface AppointmentRepository extends JpaRepository<Appointment, UUID> {
    List<Appointment> findByProfessionalIdAndAppointmentDateAndStatusNotOrderByStartTimeAsc(
        UUID professionalId, LocalDate appointmentDate, AppointmentStatus excludedStatus
    );
}
