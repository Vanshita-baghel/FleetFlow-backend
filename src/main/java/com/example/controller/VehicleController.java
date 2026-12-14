package com.example.controller;

import java.util.List;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.dto.TripResponseDto;
import com.example.dto.VehicleDto;
import com.example.entity.Owner;
import com.example.entity.Vehicle;
import com.example.repository.OwnerRepository;
import com.example.repository.VehicleRepository;
import com.example.service.VehicleService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/vehicle")
public class VehicleController{

    @Autowired
    private VehicleService vehicleService;

    @Autowired
    private OwnerRepository ownerRepository;

    @Autowired
    private VehicleRepository vehicleRepository;

    @Autowired
    private ModelMapper modelMapper;

    public Owner getOwner(Authentication authentication){
        String email= authentication.getName();
        return ownerRepository.findByEmail(email).orElseThrow(()-> new RuntimeException("owner not found!"));
    }

    @PostMapping                       //-> WOKRING
    @PreAuthorize("hasRole('OWNER')")
    public Vehicle addVehicle(@Valid @RequestBody Vehicle vehicle, Authentication authentication){
        Owner owner= getOwner(authentication);
        vehicle.setOwner(owner);
        return vehicleService.addVehicle(vehicle, owner);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('OWNER')")
    public String deleteVehicle(@PathVariable String id){
        return vehicleService.deleteVehicle(id);
    }

    //available vehicle with suitable capacity
    @GetMapping("/suitableVehicle")
    @PreAuthorize("hasRole('OWNER')")
    public List<VehicleDto> findSuitableVehicle(@RequestParam String status ,@RequestParam double weight){
        List<Vehicle> vehicles= vehicleService.findVehicle(status, weight);
        List<VehicleDto> vehicleDtos= vehicles.stream().map(vehicle -> modelMapper.map(vehicle, VehicleDto.class)).toList();

        return vehicleDtos;
    }

    @GetMapping("/getAllTrips")
    @PreAuthorize("hasRole('OWNER')")
    public List<TripResponseDto> getAllTripsByVehicleId(@RequestParam String vehicleId){
        return vehicleService.getAllTripsByVehicleId(vehicleId);
    }

    @GetMapping("/count")
    @PreAuthorize("hasRole('OWNER')")
    public long countVehicles(Authentication authentication){
        String email= authentication.getName();
        Owner owner= ownerRepository.findByEmail(email).orElseThrow(()-> new RuntimeException("no owner exists with this email"));
        return vehicleRepository.countByOwnerId(owner.getId());
    }

    @GetMapping
    @PreAuthorize("hasRole('OWNER')")
    public List<Vehicle> getVehicles(Authentication authentication){
        Owner o= getOwner(authentication);
        return vehicleService.getVehicles(o);
    }
    
}