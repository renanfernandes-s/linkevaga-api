package br.com.linkevaga.repository;

import br.com.linkevaga.domain.entity.WorkingHour;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface WorkingHourRepository extends JpaRepository<WorkingHour, UUID> {
    Optional<WorkingHour> findByProfessionalIdAndDayOfWeekAndActiveTrue(UUID professionalId, Short dayOfWeek);
    List<WorkingHour> findByProfessionalIdOrderByDayOfWeekAsc(UUID professionalId);
}
