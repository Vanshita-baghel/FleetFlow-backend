package com.example.service.impl;

import java.util.List;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.dto.TripResponseDto;
import com.example.dto.VehicleDto;
import com.example.entity.Owner;
import com.example.entity.Trip;
import com.example.entity.Vehicle;
import com.example.repository.VehicleRepository;
import com.example.service.VehicleService;
import com.example.entity.Vehicle.Status;

@Service
public class VehicleServiceImpl implements VehicleService{

    @Autowired
    private VehicleRepository vehicleRepository;

    @Autowired
    private ModelMapper modelMapper;

    //crud
    public Vehicle addVehicle(Vehicle vehicle, Owner owner){
        if(vehicle.getStatus()==null){
            vehicle.setStatus(Status.AVAILABLE);
        }
        vehicle.setOwner(owner);
        Vehicle savedVehicle=vehicleRepository.save(vehicle);
        return savedVehicle;
    }

    public Vehicle getVehicleById(String id){
        Vehicle vehicle= vehicleRepository.findByVehicleId(id).orElseThrow(()->new RuntimeException("vehicle not found"));
        return vehicle;
    }

    // public Vehicle updateVehicle(String id, VehicleDto updatedVehicle){
    //     Vehicle vehicle= vehicleRepository.findByVehicleId(id).get();
    //     vehicleRepository.save(vehicle);
    //     return vehicle;
    // }

    public String deleteVehicle(String id){
        Vehicle vehicle= vehicleRepository.findByVehicleId(id).get();
        vehicleRepository.delete(vehicle);
        return "deleted successfully";
    }

    public List<Vehicle> getAllVehicles(){
        List<Vehicle> vehicles= vehicleRepository.findAll();
        return vehicles;
    }

    public List<Vehicle> findVehicle(String status, double capacity){
        return vehicleRepository.findByStatusAndCapacityGreaterThanEqual(Status.valueOf(status.trim().toUpperCase()), capacity);
    }

    public Vehicle updateStatus(String id, String newStatus){
        Vehicle vehicle= vehicleRepository.findByVehicleId(id).get();
        vehicle.setStatus(Status.valueOf(newStatus.trim().toUpperCase()));
        return vehicleRepository.save(vehicle);
    }

    public List<TripResponseDto> getAllTripsByVehicleId(String vehicleId){
        Vehicle vehicle= vehicleRepository.findByVehicleId(vehicleId).get();
        List<Trip> trips= vehicle.getTrips();
        return trips.stream()
            .map(trip-> modelMapper.map(trip, TripResponseDto.class))
            .toList();
    }

    public List<Vehicle> getVehicles(Owner owner){
        return vehicleRepository.findByOwner(owner);
    }

    

}