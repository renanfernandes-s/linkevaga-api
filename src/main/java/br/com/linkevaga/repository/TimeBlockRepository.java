package br.com.linkevaga.repository;

import br.com.linkevaga.domain.entity.TimeBlock;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface TimeBlockRepository extends JpaRepository<TimeBlock, UUID> {
    List<TimeBlock> findByProfessionalIdAndBlockDate(UUID professionalId, LocalDate blockDate);
    List<TimeBlock> findByProfessionalIdAndBlockDateGreaterThanEqualOrderByBlockDateAsc(UUID professionalId, LocalDate fromDate);
}
