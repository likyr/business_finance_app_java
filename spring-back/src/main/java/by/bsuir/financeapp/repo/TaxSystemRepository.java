package by.bsuir.financeapp.repo;

import by.bsuir.financeapp.entity.TaxSystemEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface TaxSystemRepository extends JpaRepository<TaxSystemEntity, Integer> {

    Optional<TaxSystemEntity> findBySystemName(String systemName);
}

