package com.example.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import lombok.Data;

@Entity
@Data
public class Owner {
    @Id
    @GeneratedValue
    private Long id;

    private String companyName;

    private String name;

    @Column(nullable=false, unique = true)
    private String email;

    private String phoneNumber;
    
    private boolean profileComplete;

    public enum Role{
        Owner,
        Driver,
        Customer
    }

    @Enumerated(EnumType.STRING)
    private Role role;

}
