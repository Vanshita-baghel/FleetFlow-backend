package com.example.controller;

import java.time.LocalDate;
import java.util.List;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cglib.core.Local;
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

import com.example.dto.DriverDto;
import com.example.entity.Driver;
import com.example.entity.Owner;
import com.example.entity.Trip;
import com.example.repository.DriverRepository;
import com.example.repository.OwnerRepository;
import com.example.repository.TripRepository;
import com.example.service.DriverService;

@RestController
@RequestMapping("/api/driver")
public class DriverController {

    @Autowired
    private DriverService driverService;

    @Autowired
    private DriverRepository driverRepository;

    @Autowired
    private OwnerRepository ownerRepository;

    @Autowired
    private TripRepository tripRepository;

    @Autowired
    private ModelMapper modelMapper;

    @PostMapping("/addDriver")                                  // --> working
    @PreAuthorize("hasRole('OWNER')")
    public Driver addDriver(@RequestBody Driver driver){
        return driverService.addDriver(driver);
    }
    
    @GetMapping("/getById")                                      // --> working
    @PreAuthorize("hasRole('OWNER')")
    public Driver getDriver(@RequestParam Long id ){
        return driverService.getDriver(id);
    }

    @GetMapping("/getAllDrivers")                               // --> working
    @PreAuthorize("hasRole('OWNER')")
    public List<Driver> getAll(){
        return driverService.getAllDrivers();
    }

    @PutMapping("/updateDriver")                                // --> working
    @PreAuthorize("hasRole('OWNER')")
    public Driver updateDriver(@RequestParam Long id, @RequestBody DriverDto driverDto){
        return driverService.updateDriver(id, driverDto);
    }

    @DeleteMapping("/deleteDriver")
    @PreAuthorize("hasRole('OWNER')")
    public String deleteDriver(@RequestParam Long id){
        return driverService.deleteDriver(id);
    }



                                                //FEATURES
                                                
    @GetMapping("/getAvailableDrivers")   //DONE
    @PreAuthorize("hasRole('OWNER')")
    public List<DriverDto> getAvailableDrivers(){
        List<Driver> availableDrivers= driverService.findByStatus("available");

        List<DriverDto> driverDtos= availableDrivers.stream().map(driver-> modelMapper.map(driver, DriverDto.class)).toList();

        return driverDtos;
    }

    @GetMapping("/count")
    @PreAuthorize("hasRole('OWNER')")
    public long getDriverCount(Authentication authentication){
        String email= authentication.getName();
        Owner owner= ownerRepository.findByEmail(email).orElseThrow(()-> new RuntimeException("no owner exists with this email"));
        return driverRepository.countByOwnerId(owner.getId());
    }

    @PutMapping("/start/{tripId}")
    @PreAuthorize("hasRole('DRIVER')")
    public Trip startTrip(@PathVariable Long tripId){
        Trip trip= tripRepository.findById(tripId).orElseThrow();
        trip.setStatus(Trip.Status.ONGOING);
        trip.setStartDate(LocalDate.now());

        return tripRepository.save(trip);
    }
}