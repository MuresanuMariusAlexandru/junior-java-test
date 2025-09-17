package com.example.carins.web;

import com.example.carins.model.Car;
import com.example.carins.model.Claim;
import com.example.carins.model.InsurancePolicy;
import com.example.carins.service.CarService;
import com.example.carins.web.dto.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.stream.Stream;

@RestController
@RequestMapping("/api")
public class CarController {

    private final CarService service;

    public CarController(CarService service) {
        this.service = service;
    }

    @GetMapping("/cars")
    public List<CarDto> getCars() {
        return service.listCars().stream().map(this::toDto).toList();
    }

    @GetMapping("/cars/{carId}/insurance-valid")
    public ResponseEntity<?> isInsuranceValid(@PathVariable Long carId, @RequestParam String date) {
        // TODO: validate date format and handle errors consistently
        LocalDate d = LocalDate.parse(date);
        boolean valid = service.isInsuranceValid(carId, d);
        return ResponseEntity.ok(new InsuranceValidityResponse(carId, d.toString(), valid));
    }

    @PostMapping("/cars/{carId}/claims")
    public ResponseEntity<?> addClaim(@PathVariable Long carId, @RequestBody ClaimRequestDto claim) {
        Claim savedClaim = service.addClaim(carId, claim);
        ClaimResponseDto claimDto = toDto(savedClaim);
        URI location = ServletUriComponentsBuilder.fromCurrentContextPath()
                .path("/api/claims/{id}")
                .buildAndExpand(savedClaim.getId())
                .toUri();
        return ResponseEntity.created(location).body(claimDto);
    }


    @GetMapping("/cars/{carId}/history")
    public List<EventDto> getCarHistory(@PathVariable Long carId) {
        List<Claim> claims = service.listClaims(carId);
        List<InsurancePolicy> policies = service.listInsurance(carId);
        List<EventDto> claimEvents = toEventDtosFromClaims(claims);
        List<EventDto> policyEvents = toEventDtosFromPolicies(policies);
        return Stream.of(claimEvents, policyEvents)
                .flatMap(List::stream)
                .sorted()
                .toList();
    }

    private CarDto toDto(Car c) {
        var o = c.getOwner();
        return new CarDto(c.getId(), c.getVin(), c.getMake(), c.getModel(), c.getYearOfManufacture(),
                o != null ? o.getId() : null,
                o != null ? o.getName() : null,
                o != null ? o.getEmail() : null);
    }

    private ClaimResponseDto toDto(Claim c) {
        var car = c.getCar();
        return new ClaimResponseDto(c.getId(), c.getClaimDate().toString(), c.getDescription(), c.getAmount(),
                car != null ? car.getId() : null);
    }

    private List<EventDto> toEventDtosFromClaims(List<Claim> claims){
        if (claims == null) return Collections.emptyList();
        return claims.stream()
                .map(claim -> new EventDto(
                        claim.getClaimDate(),
                        EventType.INSURANCE_CLAIM,
                        claim.getAmount()
                ))
                .toList();
    }

    private List<EventDto> toEventDtosFromPolicies(List<InsurancePolicy> policies){
        if (policies == null) return Collections.emptyList();
        return policies.stream()
                .flatMap(policy -> Stream.of(
                        new EventDto(policy.getStartDate(), EventType.INSURANCE_START, null),
                        new EventDto(policy.getEndDate(), EventType.INSURANCE_END, null)
                ))
                .toList();
    }

    public record InsuranceValidityResponse(Long carId, String date, boolean valid) {}
}
