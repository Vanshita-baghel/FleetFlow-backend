package com.example.dto;

import lombok.Data;

@Data
public class LocationUpdateRequest {

    private long tripId;
    private Double latitude;
    private Double longitude;
    
}
