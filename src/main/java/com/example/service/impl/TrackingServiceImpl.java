package com.example.service.impl;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import com.example.entity.Driver;
import com.example.entity.Trip;
import com.example.entity.Trip.Status;
import com.example.entity.Vehicle;
import com.example.repository.DriverRepository;
import com.example.repository.TripRepository;
import com.example.repository.VehicleRepository;
import com.example.service.TrackingService;
import com.example.util.DistanceUtil;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class TrackingServiceImpl implements TrackingService{
    
    @Autowired
    private TripRepository tripRepository;

    @Autowired
    private DriverRepository driverRepository;

    @Autowired 
    private VehicleRepository vehicleRepository;

    @Autowired
    private DistanceUtil distanceUtil;

    @Autowired
    private SimpMessagingTemplate messagingTemplate;
    

    public void processLocationUpdate(Long tripId, Double lat, Double lon){

        Trip trip= tripRepository.findById(tripId).orElseThrow(()-> new RuntimeException("Trip not active"));

        if(!trip.getStatus().equals(Status.ONGOING)){
            log.info("trip sttaus not ongoing");
            return;
        }

        if(lat==null || lon==null){
            log.info("lat and longitudes cant be null");
            return;
        }

        trip.setCurrentLatitude(lat);
        trip.setCurrentLongitude(lon);

        double distance= distanceUtil.calculateDistance(lat, lon, trip.getDestinationLatitude(), trip.getDestinationLongitude());

        if(distance < 0.1){

            trip.setStatus(Trip.Status.COMPLETED);
            trip.setEndDate(java.time.LocalDate.now());

            // free resources
            Driver driver = trip.getDriver();
            Vehicle vehicle = trip.getVehicle();

            vehicle.setCurrentLatitude(lat);
            vehicle.setCurrentLongitude(lon);

            driver.setStatus(Driver.Status.AVAILABLE);
            vehicle.setStatus(Vehicle.Status.AVAILABLE);

            driverRepository.save(driver);
            vehicleRepository.save(vehicle);
        }

        tripRepository.save(trip);

        log.info("Broadcasting to topic: /topic/trip/"+tripId);

        messagingTemplate.convertAndSend(
            "/topic/trip/"+tripId,
            Map.of(
                "tripId",tripId,
                "latitude", lat,
                "longitude",lon,
                "status",trip.getStatus()
            )
        );

    }

    
}
