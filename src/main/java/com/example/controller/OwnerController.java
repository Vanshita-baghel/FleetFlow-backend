package com.example.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.dto.OwnerRequest;
import com.example.entity.Owner;
import com.example.repository.OwnerRepository;
import com.example.service.OwnerService;

@RestController
@RequestMapping("/api/owner")
public class OwnerController {

    @Autowired
    private OwnerService ownerService;

    @Autowired
    private OwnerRepository ownerRepository;
    
    @PostMapping("/owners/setup-profile")
    public Owner setUpProfile(@RequestBody OwnerRequest request, Authentication authentication){
        OAuth2User user= (OAuth2User)authentication.getPrincipal();

        String email= user.getAttribute("email");
        Owner owner= ownerRepository.findByEmail(email).orElseThrow(() -> new RuntimeException("Owner not found"));
        owner.setName(user.getAttribute("name"));
        owner.setPhoneNumber(request.getPhoneNumber());
        owner.setCompanyName(request.getCompanyName());
        owner.setProfileComplete(true);

        return ownerRepository.save(owner);
    }

    @GetMapping("/me")
    public Owner getOwner(Authentication authentication){
        String email= authentication.getName();

        return ownerRepository.findByEmail(email)
                                .orElseThrow(()-> new RuntimeException("Owner not found"));
    }


}
