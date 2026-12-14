package com.example.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.entity.Owner;
import com.example.entity.Vehicle;
import com.example.entity.Vehicle.Status;

@Repository
public interface VehicleRepository extends JpaRepository<Vehicle, String>{

    public List<Vehicle> findByStatusAndCapacityGreaterThanEqual(Status status, double cap);

    public int countByStatus(Status status);

    public Optional<Vehicle> findByVehicleId(String id);


    public long countByOwnerId(Long id);

    public List<Vehicle> findByOwnerEmail(String ownerEmail);

    public List<Vehicle> findByOwner(Owner owner);
}