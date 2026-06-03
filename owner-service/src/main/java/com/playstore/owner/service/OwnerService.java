package com.playstore.owner.service;

import com.playstore.owner.dto.OwnerDto;

public interface OwnerService {
    OwnerDto registerOwner(OwnerDto ownerDto);
    String loginOwner(String username, String password);
    OwnerDto getOwnerById(Long ownerId);
}
