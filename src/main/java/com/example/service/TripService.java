package com.example.service;

import java.util.List;

// import com.example.dto.PaymentResponseDto;
import com.example.dto.TripRequestDto;
import com.example.dto.TripResponseDto;
import com.example.entity.Trip;

// import com.example.dto.TripRequestDto;
// import com.example.dto.TripResponseDto;
// import com.example.entity.Trip;
// import com.example.entity.Driver;

// import java.util.List;

public interface TripService {
    
    public Trip createTrip(String email, TripRequestDto tripRequest);

    public Trip getTripById(Long id);

    public Trip completeTrip(Long id);

    // public List<PaymentResponseDto> getPaymentsByTripId(Long tripId);

    public TripResponseDto updateTripStatus(Long tripId, String status);

    public TripResponseDto cancelTrip(Long id);

    // public List<TripResponseDto> getTripByStatus(String status);

    public List<TripResponseDto> getTripsByDateRange(String startDate, String endDate);

    public List<Trip> getTrips(String email);

    public List<Trip> getActiveTrips(String email);
}
