package com.example.service;

import org.springframework.beans.factory.annotation.Autowired;

import com.example.repository.TripRepository;

public interface TrackingService {

    public void processLocationUpdate(Long tripId, Double lat, Double lon);

    
} 
