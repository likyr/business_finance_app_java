package by.bsuir.financeapp.repo;

import by.bsuir.financeapp.entity.IncomeEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface IncomeRepository extends JpaRepository<IncomeEntity, Integer> {

    List<IncomeEntity> findByUserId(Integer userId);

    List<IncomeEntity> findByUserIdAndDateGreaterThanEqualAndDateLessThan(Integer userId, LocalDate start, LocalDate end);
}

