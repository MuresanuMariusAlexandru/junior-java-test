package com.example.carins.web;

import com.example.carins.model.Claim;
import com.example.carins.service.ClaimService;
import com.example.carins.web.dto.ClaimResponseDto;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class ClaimController {
    private final ClaimService service;

    public ClaimController(ClaimService service) {
        this.service = service;
    }

    @GetMapping("/claims/{claimId}")
    public ClaimResponseDto getClaim(@PathVariable Long claimId) {
        return toDto(service.getClaimById(claimId));
    }

    private ClaimResponseDto toDto(Claim c) {
        var car = c.getCar();
        return new ClaimResponseDto(c.getId(), c.getClaimDate().toString(), c.getDescription(), c.getAmount(),
                car != null ? car.getId() : null);
    }
}
