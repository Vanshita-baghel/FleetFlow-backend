package com.example.service;

import java.util.List;

import com.example.dto.TripResponseDto;
import com.example.dto.VehicleDto;
import com.example.entity.Owner;
import com.example.entity.Vehicle;

public interface VehicleService{
    
    //crud for vehicles

    public Vehicle addVehicle(Vehicle vehicle, Owner owner);

    public List<Vehicle> getVehicles(Owner owner);

    public Vehicle getVehicleById(String id);

    // public Vehicle updateVehicle(String id, VehicleDto updatedVehicle);

    public String deleteVehicle(String id);

    public List<Vehicle> getAllVehicles();

    public List<Vehicle> findVehicle(String status, double capacity);

    public Vehicle updateStatus(String id, String newStatus);

    public List<TripResponseDto> getAllTripsByVehicleId(String vehicleId);
} 