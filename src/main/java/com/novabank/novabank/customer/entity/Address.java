package com.novabank.novabank.customer.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

@Embeddable
public class Address {
    @Column(name = "ADDRESS_LINE", nullable = false, length = 200)
    private String addressLine;

    @Column(name = "CITY", nullable = false, length = 80)
    private String city;

    @Column(name = "POSTAL_CODE", length = 20)
    private String postalCode;

    @Column(name = "COUNTRY", nullable = false, length = 60)
    private String country;

    protected Address() {
        // exigé par JPA
    }

    public Address(String addressLine, String city, String postalCode, String country) {
        this.addressLine = addressLine;
        this.city = city;
        this.postalCode = postalCode;
        this.country = country;
    }

    public String getAddressLine() {
        return addressLine;
    }

    public String getCity() {
        return city;
    }

    public String getPostalCode() {
        return postalCode;
    }

    public String getCountry() {
        return country;
    }

}
