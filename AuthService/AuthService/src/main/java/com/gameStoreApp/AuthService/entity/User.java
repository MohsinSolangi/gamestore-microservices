package com.gameStoreApp.AuthService.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Entity
@AllArgsConstructor
@NoArgsConstructor
@Data
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;
    @Column(unique = true ,nullable = false)
    private String username;
    @Column(unique = true ,nullable = false)
    private String email;
    private String password;

    private int age;
    @Column(updatable = false)
    private LocalDate createDate;

    @Enumerated(EnumType.STRING)
    private Role role;

    public enum Role {
        USER,
        ADMIN
    }


    @PrePersist
    protected void onCreate() {
        createDate = LocalDate.now();
    }

}
