package com.novabank.novabank.customer.dto;

import com.novabank.novabank.customer.entity.Address;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AddressDto(
        @NotBlank @Size(max = 200) String addressLine,
        @NotBlank @Size(max = 80) String city,
        @Size(max = 20) String postalCode,
        @NotBlank @Size(max = 60) String country

) {
    public Address toEntity() {
        return new Address(addressLine, city, postalCode, country);
    }

    public static AddressDto from(Address address) {
        return new AddressDto(address.getAddressLine(), address.getCity(),
                address.getPostalCode(), address.getCountry());
    }

}
