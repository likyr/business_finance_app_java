package by.bsuir.financeapp.repo;

import by.bsuir.financeapp.entity.OrganisationEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrganisationRepository extends JpaRepository<OrganisationEntity, Integer> {
}

