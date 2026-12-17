package br.com.linkevaga.repository;

import br.com.linkevaga.domain.entity.Professional;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.UUID;

public interface ProfessionalRepository extends JpaRepository<Professional, UUID> {
    Optional<Professional> findBySlug(String slug);
}
