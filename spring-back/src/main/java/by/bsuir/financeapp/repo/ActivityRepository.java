package by.bsuir.financeapp.repo;

import by.bsuir.financeapp.entity.ActivityEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ActivityRepository extends JpaRepository<ActivityEntity, Integer> {

    Optional<ActivityEntity> findByActivityName(String activityName);
}

