package com.example.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.dto.OwnerRequest;
import com.example.entity.Owner;
import com.example.repository.OwnerRepository;
import com.example.service.OwnerService;

@Service
public class OwnerServiceImpl implements OwnerService{
    
    @Autowired
    private OwnerRepository ownerRepository;

    public Owner registerUser(OwnerRequest request){
        Owner owner= new Owner();
        owner.setCompanyName(request.getCompanyName());
        owner.setPhoneNumber(request.getPhoneNumber());

        ownerRepository.save(owner);

        return owner;
    }

    public Owner getOwnerById(long id){
        return ownerRepository.findById(id).orElseThrow(()->{throw new RuntimeException("cant find owner");});
    }
}
