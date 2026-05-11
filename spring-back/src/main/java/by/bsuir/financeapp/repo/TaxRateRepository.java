package by.bsuir.financeapp.repo;

import by.bsuir.financeapp.entity.TaxRateEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TaxRateRepository extends JpaRepository<TaxRateEntity, Integer> {

    List<TaxRateEntity> findByTaxSystemId(Integer taxSystemId);

    Optional<TaxRateEntity> findByTaxSystemIdAndTaxType(Integer taxSystemId, String taxType);
}

