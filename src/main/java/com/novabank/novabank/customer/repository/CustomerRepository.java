package com.novabank.novabank.customer.repository;

import com.novabank.novabank.customer.entity.Customer;
import com.novabank.novabank.customer.entity.KycStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CustomerRepository extends JpaRepository<Customer, Long> {
    Optional<Customer> findByUserId(Long userId);

    boolean existsByUserId(Long userId);

    boolean existsByNationalId(String nationalId);

    Page<Customer> findByKycStatus(KycStatus kycStatus, Pageable pageable);
}
