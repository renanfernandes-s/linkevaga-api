package br.com.linkevaga.repository;

import br.com.linkevaga.domain.entity.ServiceItem;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface ServiceItemRepository extends JpaRepository<ServiceItem, UUID> {
    List<ServiceItem> findByProfessionalIdAndActiveTrueOrderByPriceCentsAsc(UUID professionalId);
    List<ServiceItem> findByProfessionalIdOrderByActiveDescCategoryAscNameAsc(UUID professionalId);
}
