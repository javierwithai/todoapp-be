-- Tasks of the users (specs/TODO_APP-47_create-task). Title and description: at most 100 and 1000 characters (utf8mb4,
-- so characters, not bytes). creation_date and completion_date: stored in UTC with microseconds; completion_date is
-- empty until the task is completed. A task always belongs to an existing user.
CREATE TABLE tasks (
    id              BIGINT        NOT NULL AUTO_INCREMENT,
    user_id         BIGINT        NOT NULL,
    title           VARCHAR(100)  NOT NULL,
    description     VARCHAR(1000) NOT NULL,
    state           VARCHAR(20)   NOT NULL,
    creation_date   DATETIME(6)   NOT NULL,
    completion_date DATETIME(6)   NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_tasks_user FOREIGN KEY (user_id) REFERENCES users (id)
);
