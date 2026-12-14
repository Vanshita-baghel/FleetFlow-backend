package com.example.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.dto.LocationUpdateRequest;
import com.example.service.TrackingService;

@RestController
@RequestMapping("/tracking")
public class TrackingController {

    @Autowired
    private TrackingService trackingService;

    @PutMapping("/update")
    public ResponseEntity<String> updateLocation(@RequestBody LocationUpdateRequest request){
        trackingService.processLocationUpdate(request.getTripId(),request.getLatitude(), request.getLongitude());
        return ResponseEntity.ok("Location updated");
    }
    
}
