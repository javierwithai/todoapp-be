package com.javiermediavillavegas.todoapp.repository.task;

import com.javiermediavillavegas.todoapp.repository.task.entity.TaskEntity;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/** Spring Data access to the tasks table. Used only inside the task repository. */
public interface TaskJpaRepository extends JpaRepository<TaskEntity, Long> {

    /** The tasks of a user, oldest first. The id breaks ties, so the order is deterministic. */
    List<TaskEntity> findByUserIdOrderByCreationDateAscIdAsc(Long userId);

    /** Reads the task with a write lock on its row, held until the transaction ends. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select task from TaskEntity task where task.id = :id")
    Optional<TaskEntity> findAndLockById(@Param("id") Long id);
}
