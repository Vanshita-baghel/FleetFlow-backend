package com.example.entity;

import java.time.LocalDate;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;

@Entity
@AllArgsConstructor
@NoArgsConstructor
@Data
public class Vehicle{

    @Id
    @NotNull(message = "vehicle id can't be null")
    private String vehicleId;

    @Column(nullable = false)
    private String model;

    private double capacity;  //in tons

    @Enumerated(EnumType.STRING)
    private Status status;  //available, on-duty, under-maintenance

    private Double currentLatitude;

    private Double currentLongitude;

    @OneToMany(mappedBy = "vehicle")
    @JsonIgnore
    private List<Trip> trips;

    @ManyToOne
    @JoinColumn(name = "owner_id")
    @JsonIgnore
    private Owner owner;

    public enum Status{
        AVAILABLE,
        ON_DUTY,
        UNDER_MAINTENANCE
    }
}