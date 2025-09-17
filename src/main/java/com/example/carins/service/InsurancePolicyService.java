package com.example.carins.service;

import com.example.carins.model.InsurancePolicy;
import com.example.carins.repo.InsurancePolicyRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;


@Service
public class InsurancePolicyService {
    private static final Logger log = LoggerFactory.getLogger(InsurancePolicyService.class);
    private final InsurancePolicyRepository policyRepository;

    public InsurancePolicyService(InsurancePolicyRepository policyRepository) {
        this.policyRepository = policyRepository;
    }

    @Scheduled(cron = "0 0 0 * * ?") // every day at 00:00
    public void logExpiredPolicies() {
        LocalDate yesterday = LocalDate.now().minusDays(1);

        List<InsurancePolicy> expiredPolicies = policyRepository.findAll().stream()
                .filter(p -> p.getEndDate().isEqual(yesterday))
                .toList();
        for (InsurancePolicy policy : expiredPolicies) {
            log.info("Policy {} for car {} expired on {}",
                    policy.getId(), policy.getCar().getId(), policy.getEndDate());
        }
    }

    
}
