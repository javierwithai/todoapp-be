package com.javiermediavillavegas.todoapp.domain.model;

/** Where a task is in its life. */
public enum TaskState {
    /** Not yet started. */
    PENDING,
    /** Started. */
    IN_PROGRESS,
    /** Finished. */
    COMPLETED
}
