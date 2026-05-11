package by.bsuir.financeapp.repo;

import by.bsuir.financeapp.entity.TaxRateEnEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TaxRateEnRepository extends JpaRepository<TaxRateEnEntity, Integer> {

    List<TaxRateEnEntity> findAll();

    Optional<TaxRateEnEntity> findByRegionIdAndActivityId(Integer regionId, Integer activityId);
}

