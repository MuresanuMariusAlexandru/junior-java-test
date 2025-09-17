package com.example.carins.service;

import com.example.carins.model.Claim;
import com.example.carins.repo.ClaimRepository;
import org.springframework.stereotype.Service;

import java.util.NoSuchElementException;

@Service
public class ClaimService {
    private final ClaimRepository claimRepository;

    public ClaimService(ClaimRepository claimRepository) {
        this.claimRepository = claimRepository;
    }

    public Claim getClaimById(Long claimId){
        return claimRepository.findById(claimId)
                .orElseThrow(() -> new NoSuchElementException("Claim with id " + claimId + " not found"));
    }
}
