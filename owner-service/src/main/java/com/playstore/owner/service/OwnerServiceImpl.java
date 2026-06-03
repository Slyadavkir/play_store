package com.playstore.owner.service;

import com.playstore.owner.dto.OwnerDto;
import com.playstore.owner.entity.Owner;
import com.playstore.owner.exception.ResourceNotFoundException;
import com.playstore.owner.repository.OwnerRepository;
import com.playstore.owner.security.JwtUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class OwnerServiceImpl implements OwnerService {

    private final OwnerRepository ownerRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtils jwtUtils;

    @Autowired
    public OwnerServiceImpl(OwnerRepository ownerRepository, PasswordEncoder passwordEncoder, JwtUtils jwtUtils) {
        this.ownerRepository = ownerRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtils = jwtUtils;
    }

    @Override
    public OwnerDto registerOwner(OwnerDto ownerDto) {
        if (ownerRepository.findByUsername(ownerDto.getUsername()).isPresent()) {
            throw new IllegalArgumentException("Username already exists.");
        }
        Owner owner = Owner.builder()
                .username(ownerDto.getUsername())
                .password(passwordEncoder.encode(ownerDto.getPassword()))
                .email(ownerDto.getEmail())
                .role("OWNER")
                .build();
        Owner savedOwner = ownerRepository.save(owner);
        return mapToDto(savedOwner);
    }

    @Override
    public String loginOwner(String username, String password) {
        Owner owner = ownerRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("Invalid username or password."));
        if (!passwordEncoder.matches(password, owner.getPassword())) {
            throw new IllegalArgumentException("Invalid username or password.");
        }
        return jwtUtils.generateToken(owner.getId(), owner.getUsername(), owner.getRole());
    }

    @Override
    public OwnerDto getOwnerById(Long ownerId) {
        Owner owner = ownerRepository.findById(ownerId)
                .orElseThrow(() -> new ResourceNotFoundException("Owner", "id", ownerId));
        return mapToDto(owner);
    }

    private OwnerDto mapToDto(Owner owner) {
        return OwnerDto.builder()
                .id(owner.getId())
                .username(owner.getUsername())
                .email(owner.getEmail())
                .role(owner.getRole())
                .build();
    }
}
