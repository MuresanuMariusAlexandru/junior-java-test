package com.example.carins.service;

import com.example.carins.model.Car;
import com.example.carins.model.Claim;
import com.example.carins.model.InsurancePolicy;
import com.example.carins.repo.CarRepository;
import com.example.carins.repo.ClaimRepository;
import com.example.carins.repo.InsurancePolicyRepository;
import com.example.carins.web.dto.ClaimRequestDto;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.NoSuchElementException;

@Service
public class CarService {
    private static final LocalDate MIN_DATE = LocalDate.of(1970, 1, 1);
    private static final LocalDate MAX_DATE = LocalDate.of(2099, 12, 31);

    private final CarRepository carRepository;
    private final InsurancePolicyRepository policyRepository;
    private final ClaimRepository claimRepository;

    public CarService(CarRepository carRepository, InsurancePolicyRepository policyRepository,
                      ClaimRepository claimRepository) {
        this.carRepository = carRepository;
        this.policyRepository = policyRepository;
        this.claimRepository = claimRepository;
    }

    public boolean carExists(Long id){return carRepository.findById(id).isPresent();}

    public List<Car> listCars() {
        return carRepository.findAll();
    }

    public boolean isInsuranceValid(Long carId, LocalDate date) {
        if (carId == null || date == null) return false;
        if(!carExists(carId)) throw new NoSuchElementException("Car with id " + carId + " not found");
        if(date.isBefore(MIN_DATE) || date.isAfter(MAX_DATE))
            throw new IllegalArgumentException("claimDate must be between " + MIN_DATE + " and " + MAX_DATE);
        return policyRepository.existsActiveOnDate(carId, date);
    }

    public List<InsurancePolicy> listInsurance(Long carId) {
        Car car = findCar(carId);
        return policyRepository.findByCar(car);
    }

    public List<Claim> listClaims(Long carId) {
        Car car = findCar(carId);
        return claimRepository.findByCar(car);
    }

    public Claim addClaim(Long carId, ClaimRequestDto dto) {
        Car car = findCar(carId);
        LocalDate claimDate = LocalDate.parse(dto.claimDate());
        Claim claim = new Claim();
        claim.setCar(car);
        claim.setClaimDate(claimDate);
        claim.setDescription(dto.description());
        claim.setAmount(dto.amount());
        return claimRepository.save(claim);
    }

    protected Car findCar(Long carId){
        return carRepository.findById(carId)
                .orElseThrow(() -> new NoSuchElementException("Car with id " + carId + " not found"));
    }
}
