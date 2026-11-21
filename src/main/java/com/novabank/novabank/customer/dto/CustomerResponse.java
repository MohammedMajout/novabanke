package com.novabank.novabank.customer.dto;

import com.novabank.novabank.customer.entity.Customer;
import com.novabank.novabank.customer.entity.KycStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record CustomerResponse(Long id,
   Long userId,
   String firstName,
   String lastName,
   LocalDate birthDate,
   String nationalId,
   String phone,
   AddressDto address,
   KycStatus kycStatus,
   String kycRejectionReason,
   String kycReviewedBy,
   LocalDateTime kycReviewedAt,
   LocalDateTime createdAt) {

    public static CustomerResponse from(Customer c) {
        return new CustomerResponse(
                c.getId(), c.getUserId(), c.getFirstName(), c.getLastName(), c.getBirthDate(),
                c.getNationalId(), c.getPhone(), AddressDto.from(c.getAddress()),
                c.getKycStatus(), c.getKycRejectionReason(), c.getKycReviewedBy(),
                c.getKycReviewedAt(), c.getCreatedAt());
    }

}
