package com.example.dto;

import lombok.Data;

@Data
public class TripRequestDto {

    private String vehicleId;
    private Long driverId;
    private Long customerId;

    private String fromLocation;
    private String destination;
    private double materialWeight;
    private Double freightAmount;

    private Double destinationLatitude;
    private Double destinationLongitude;
}