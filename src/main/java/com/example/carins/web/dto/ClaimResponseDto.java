package com.example.carins.web.dto;

public record ClaimResponseDto (long id, String claimDate, String description, Integer amount, Long carID) {
}
