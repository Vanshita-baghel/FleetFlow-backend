package com.example.service.impl;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

// import com.example.dto.PaymentResponseDto;
import com.example.dto.TripRequestDto;
import com.example.dto.TripResponseDto;
import com.example.entity.Customer;
// import com.example.entity.Customer;
import com.example.entity.Driver;
// import com.example.entity.Payment;
import com.example.entity.Trip;
import com.example.entity.Vehicle;
import com.example.entity.Trip.Status;
import com.example.repository.CustomerRepository;
import com.example.repository.DriverRepository;
// import com.example.entity.Driver.Status;
import com.example.repository.TripRepository;
import com.example.repository.VehicleRepository;
// import com.example.service.CustomerService;
import com.example.service.DriverService;
import com.example.service.TripService;
import com.example.service.VehicleService;

@Service
public class TripServiceImpl implements TripService{

    @Autowired
    private DriverService driverService;

    @Autowired
    private VehicleService vehicleService;

    // @Autowired
    // private CustomerService customerService;

    @Autowired
    private TripRepository tripRepository;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private DriverRepository driverRepository;

    @Autowired
    private VehicleRepository vehicleRepository;

    @Autowired
    private ModelMapper modelMapper;

    public Trip createTrip(String email, TripRequestDto request){

        Vehicle vehicle= vehicleService.getVehicleById(request.getVehicleId());

        Driver driver= driverService.getDriver(request.getDriverId());

        Customer customer = customerRepository.findById(request.getCustomerId()).orElseThrow(()-> new RuntimeException("customer rnot found"));

        if (driver.getStatus() != Driver.Status.AVAILABLE) {
            throw new RuntimeException("Driver not available");
        }

        if (vehicle.getStatus() != Vehicle.Status.AVAILABLE) {
            throw new RuntimeException("Vehicle not available");
        }

        // CREATE TRIP
        Trip trip = new Trip();
        trip.setDriver(driver);
        trip.setVehicle(vehicle);
        trip.setCustomer(customer);

        trip.setFromLocation(request.getFromLocation());
        trip.setDestination(request.getDestination());
        trip.setMaterialWeight(request.getMaterialWeight());
        trip.setFreightAmount(request.getFreightAmount());

        trip.setDestinationLatitude(request.getDestinationLatitude());
        trip.setDestinationLongitude(request.getDestinationLongitude());

        trip.setStartDate(LocalDate.now());
        trip.setStatus(Trip.Status.ONGOING);

        // initial tracking
        trip.setCurrentLatitude(vehicle.getCurrentLatitude());
        trip.setCurrentLongitude(vehicle.getCurrentLongitude());

        // UPDATE STATUS
        driver.setStatus(Driver.Status.ON_DUTY);
        vehicle.setStatus(Vehicle.Status.ON_DUTY);

        driverRepository.save(driver);
        vehicleRepository.save(vehicle);

        return tripRepository.save(trip);
        
    }

    public Trip completeTrip(Long tripId){
        Trip trip = tripRepository.findById(tripId)
                .orElseThrow(() -> new RuntimeException("Trip not found"));

        trip.setStatus(Trip.Status.COMPLETED);
        trip.setEndDate(LocalDate.now());

        // free resources
        Driver driver = trip.getDriver();
        Vehicle vehicle = trip.getVehicle();

        driver.setStatus(Driver.Status.AVAILABLE);
        vehicle.setStatus(Vehicle.Status.AVAILABLE);

        driverRepository.save(driver);
        vehicleRepository.save(vehicle);

        return tripRepository.save(trip);
    }

    public Trip getTripById(Long id){
        return tripRepository.findById(id).get();
    }

  
    public TripResponseDto cancelTrip(Long id){
        Trip trip= tripRepository.findById(id).orElseThrow(()-> new RuntimeException("trip not found"));
        if(trip.getStatus()== Status.COMPLETED){
            throw new RuntimeException("cnnot cancel a completed trip");
        }
        trip.setStatus(Status.CANCELLED);

        Driver driver= trip.getDriver();
        Vehicle vehicle= trip.getVehicle();
        driverService.updateStatus(driver.getDriverId(), "available");
        vehicleService.updateStatus(vehicle.getVehicleId(), "available");

        tripRepository.save(trip);
        return modelMapper.map(trip, TripResponseDto.class);
    }


    //get trips by date range and those trips which are completed or ongoing
    public List<TripResponseDto> getTripsByDateRange(String startDate, String endDate){
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        LocalDate start= LocalDate.parse(startDate, formatter);
        LocalDate end= LocalDate.parse(endDate, formatter);
        List<Trip> trips= tripRepository.findByStartDateBetween(start, end);
        return trips.stream()
            .map(trip-> modelMapper.map(trip, TripResponseDto.class))
            .toList();
    }

    public TripResponseDto updateTripStatus(Long tripId, String status){
        Trip trip= tripRepository.findById(tripId).orElseThrow(()-> new RuntimeException("trip not found"));
        trip.setStatus(Status.valueOf(status.toUpperCase()));
        tripRepository.save(trip);
        return modelMapper.map(trip, TripResponseDto.class);
    }

    public List<Trip> getTrips(String email){
        return tripRepository.findByOwnerEmail(email);
    }

    public List<Trip> getActiveTrips(String email){
        return tripRepository.findByOwnerEmailAndStatus(email, Trip.Status.ONGOING);
    }

}

