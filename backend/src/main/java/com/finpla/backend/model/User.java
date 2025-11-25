package com.finpla.backend.model;

import jakarta.persistence.*;
import java.util.UUID;

@Entity
@Table(name = "users")
public class User {
    @Id
    @GeneratedValue
    public UUID id;

    @Column(name = "firebase_uid", nullable = false, unique = true)
    public String firebaseUid;

    @Column(name = "email", unique = true)
    public String email;

    @Column(name = "display_name")
    public String displayName;
}
