package com.example.controller;

import com.example.service.TripService;
import com.example.dto.DriverDto;
import com.example.entity.Driver;
import com.example.entity.Owner;
import com.example.entity.Trip;
import com.example.entity.Trip.Status;
import com.example.repository.OwnerRepository;
import com.example.repository.TripRepository;
import com.example.dto.TripRequestDto;
import com.example.dto.TripResponseDto;

import java.util.List;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.repository.CrudRepository;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestParam;


@RestController
@RequestMapping("/api/trip")
public class TripController {
    
    @Autowired
    private TripService tripService;

    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private TripRepository tripRepository;

    @Autowired
    private OwnerRepository ownerRepository;

    @PostMapping("/create")                                                      //--> working
    public Trip createTrip(@RequestBody TripRequestDto dto, Authentication auth){
        String email= (String)auth.getPrincipal();
        return tripService.createTrip(email,dto);
    }

    @GetMapping
    public List<Trip> getTrips(Authentication auth){
        String email= (String)auth.getPrincipal();
        return tripService.getTrips(email);
    }

    @GetMapping("/active")
    public List<Trip> getActiveTrips(Authentication auth){
        String email= (String)auth.getPrincipal();
        return tripService.getActiveTrips(email);
    }

    @PutMapping("/complete/{id}")
    public Trip completeTrip(@PathVariable Long id){
        return tripService.completeTrip(id);
    }

    @GetMapping("/getTrip")                                                     //--   
    public Trip getTripById(@RequestParam Long id){
        return tripService.getTripById(id);
    }

    @PutMapping("/completeTrip")                      //--
    public Trip updateTripStatus(@RequestParam Long id){
        return tripService.completeTrip(id);
    }

    @PutMapping("/cancelTrip")                       //--    
    public TripResponseDto cancelTrip(@RequestParam Long id){
        return tripService.cancelTrip(id);
    }

    @GetMapping("/getByDateRange")
    public List<TripResponseDto> getTripsByDateRange(@RequestParam String startDate, @RequestParam String endDate){
        return tripService.getTripsByDateRange(startDate, endDate);
    }

    @GetMapping("/active-count")
    public long activeTrips(Authentication authentication){
        String email= authentication.getName();
        Status status= Status.valueOf("ONGOING");
        Owner owner= ownerRepository.findByEmail(email).orElseThrow();

        return tripRepository.countByOwnerIdAndStatus(owner.getId(), status);
    }

    @GetMapping("/completed-count")
    public long completedTrips(Authentication authentication){
        String email= authentication.getName();
        Status status= Status.valueOf("COMPLETED");
        Owner owner= ownerRepository.findByEmail(email).orElseThrow();
        return tripRepository.countByOwnerIdAndStatus(owner.getId(), status);
    }

}
