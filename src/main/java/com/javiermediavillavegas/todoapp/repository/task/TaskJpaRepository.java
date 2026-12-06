package com.javiermediavillavegas.todoapp.repository.task;

import com.javiermediavillavegas.todoapp.repository.task.entity.TaskEntity;
import org.springframework.data.jpa.repository.JpaRepository;

/** Spring Data access to the tasks table. Used only inside the task repository. */
public interface TaskJpaRepository extends JpaRepository<TaskEntity, Long> {
}
