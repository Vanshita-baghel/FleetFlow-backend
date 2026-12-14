package com.example.service;

import com.example.dto.OwnerRequest;
import com.example.entity.Owner;

public interface OwnerService {
    
    public Owner registerUser(OwnerRequest req);

    public Owner getOwnerById(long id);
}
