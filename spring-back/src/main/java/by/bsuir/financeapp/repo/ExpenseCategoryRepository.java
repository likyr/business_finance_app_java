package by.bsuir.financeapp.repo;

import by.bsuir.financeapp.entity.ExpenseCategoryEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ExpenseCategoryRepository extends JpaRepository<ExpenseCategoryEntity, Integer> {

    List<ExpenseCategoryEntity> findByUserIdOrderByNameAsc(Integer userId);

    Optional<ExpenseCategoryEntity> findByIdAndUserId(Integer id, Integer userId);

    boolean existsByUserIdAndNameIgnoreCase(Integer userId, String name);

    boolean existsByUserIdAndNameIgnoreCaseAndIdNot(Integer userId, String name, Integer id);
}
