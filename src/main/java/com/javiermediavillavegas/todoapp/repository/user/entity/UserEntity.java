package com.javiermediavillavegas.todoapp.repository.user.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import org.jspecify.annotations.Nullable;

/** A row of the users table. Mutable and with a no-arg constructor because JPA needs them (CODE_QUALITY.md). */
@Entity
@Table(name = "users")
public class UserEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 25)
    private String name;

    @Column(nullable = false, length = 25)
    private String surname;

    @Column(name = "creation_date", nullable = false)
    private Instant creationDate;

    /** Required by JPA. */
    protected UserEntity() {
    }

    public UserEntity(String name, String surname, Instant creationDate) {
        this.name = name;
        this.surname = surname;
        this.creationDate = creationDate;
    }

    /** Null until the database assigns it on the first save. */
    public @Nullable Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getSurname() {
        return surname;
    }

    public Instant getCreationDate() {
        return creationDate;
    }
}
