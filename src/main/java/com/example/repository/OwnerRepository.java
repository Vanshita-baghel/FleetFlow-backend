package com.example.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.entity.Owner;
import com.example.entity.Vehicle;

@Repository
public interface OwnerRepository extends JpaRepository<Owner,Long >{

    public Optional<Owner> findByEmail(String email);

    
} 
