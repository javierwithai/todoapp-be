-- Registered users (specs/TODO_APP-46_register-user). Name and surname: at most 25 characters (utf8mb4, so characters,
-- not bytes). creation_date: the moment the user was registered, stored in UTC with microseconds.
CREATE TABLE users (
    id            BIGINT      NOT NULL AUTO_INCREMENT,
    name          VARCHAR(25) NOT NULL,
    surname       VARCHAR(25) NOT NULL,
    creation_date DATETIME(6) NOT NULL,
    PRIMARY KEY (id)
);
