package com.javiermediavillavegas.todoapp.repository.task;

import com.javiermediavillavegas.todoapp.repository.task.entity.TaskEntity;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

/** Spring Data access to the tasks table. Used only inside the task repository. */
public interface TaskJpaRepository extends JpaRepository<TaskEntity, Long> {

    /** The tasks of a user, oldest first. The id breaks ties, so the order is deterministic. */
    List<TaskEntity> findByUserIdOrderByCreationDateAscIdAsc(Long userId);
}
