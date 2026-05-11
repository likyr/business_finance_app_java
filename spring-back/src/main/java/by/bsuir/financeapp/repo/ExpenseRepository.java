package by.bsuir.financeapp.repo;

import by.bsuir.financeapp.entity.ExpenseEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface ExpenseRepository extends JpaRepository<ExpenseEntity, Integer> {

    List<ExpenseEntity> findByUserId(Integer userId);

    List<ExpenseEntity> findByUserIdAndDateGreaterThanEqualAndDateLessThan(Integer userId, LocalDate start, LocalDate end);

    boolean existsByCategoryId(Integer categoryId);
}

