package com.javiermediavillavegas.todoapp.repository.task.entity;

import com.javiermediavillavegas.todoapp.domain.model.TaskState;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import org.jspecify.annotations.Nullable;

/**
 * A row of the tasks table. Mutable and with a no-arg constructor because JPA needs them (CODE_QUALITY.md). The user
 * is only an id: tasks never load their user.
 */
@Entity
@Table(name = "tasks")
public class TaskEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(nullable = false, length = 100)
    private String title;

    @Column(nullable = false, length = 1000)
    private String description;

    // A VARCHAR column: without this, Hibernate expects MySQL's own ENUM type.
    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(nullable = false, length = 20)
    private TaskState state;

    @Column(name = "creation_date", nullable = false)
    private Instant creationDate;

    /** Null unless the task is completed. */
    @Column(name = "completion_date")
    private Instant completionDate;

    /** Required by JPA. */
    protected TaskEntity() {
    }

    public TaskEntity(
            Long userId,
            String title,
            String description,
            TaskState state,
            Instant creationDate,
            Instant completionDate) {
        this.userId = userId;
        this.title = title;
        this.description = description;
        this.state = state;
        this.creationDate = creationDate;
        this.completionDate = completionDate;
    }

    /** The only values of a task that change after it is created. */
    public void changeState(TaskState newState, Instant newCompletionDate) {
        this.state = newState;
        this.completionDate = newCompletionDate;
    }

    /** Null until the database assigns it on the first save. */
    public @Nullable Long getId() {
        return id;
    }

    public Long getUserId() {
        return userId;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public TaskState getState() {
        return state;
    }

    public Instant getCreationDate() {
        return creationDate;
    }

    public Instant getCompletionDate() {
        return completionDate;
    }
}
