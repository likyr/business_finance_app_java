package by.bsuir.financeapp.repo;

import by.bsuir.financeapp.entity.CounterpartyEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CounterpartyRepository extends JpaRepository<CounterpartyEntity, Integer> {

    List<CounterpartyEntity> findByUserIdOrderByNameAsc(Integer userId);

    Optional<CounterpartyEntity> findByIdAndUserId(Integer id, Integer userId);
}
