package com.novabank.novabank.customer.service;

import com.novabank.novabank.customer.dto.CreateCustomerRequest;
import com.novabank.novabank.customer.dto.CustomerResponse;
import com.novabank.novabank.customer.dto.UpdateCustomerRequest;
import com.novabank.novabank.customer.entity.Customer;
import com.novabank.novabank.customer.entity.KycStatus;
import com.novabank.novabank.customer.repository.CustomerRepository;
import com.novabank.novabank.shared.audit.Audited;
import com.novabank.novabank.shared.dto.PageResponse;
import com.novabank.novabank.shared.event.CustomerRegistered;
import com.novabank.novabank.shared.event.KycApproved;
import com.novabank.novabank.shared.exception.BusinessRuleException;
import com.novabank.novabank.shared.exception.ConflictException;
import com.novabank.novabank.shared.exception.ResourceNotFoundException;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.Period;
import java.util.Locale;

@Service
@Transactional(readOnly = true)
public class CustomerService {
    private static final int MINIMUM_AGE = 18;

    private final CustomerRepository customers;
    private final ApplicationEventPublisher events;

    public CustomerService(CustomerRepository customers, ApplicationEventPublisher events) {
        this.customers = customers;
        this.events = events;
    }

    @Transactional
    @Audited(action = "CUSTOMER_PROFILE_CREATE", target = "'user:' + #userId")
    public CustomerResponse createProfile(Long userId, CreateCustomerRequest request) {
        if (customers.existsByUserId(userId)) {
            throw new ConflictException("CUSTOMER_ALREADY_EXISTS", "Un profil client existe déjà pour cet utilisateur");
        }
        String nationalId = request.nationalId().toUpperCase(Locale.ROOT);
        if (customers.existsByNationalId(nationalId)) {
            throw new ConflictException("NATIONAL_ID_ALREADY_USED", "Cette pièce d'identité est déjà enregistrée");
        }
        if (Period.between(request.birthDate(), LocalDate.now()).getYears() < MINIMUM_AGE) {
            throw new BusinessRuleException("CUSTOMER_UNDERAGE", "Le client doit avoir au moins " + MINIMUM_AGE + " ans");
        }

        Customer customer = new Customer(userId, request.firstName(), request.lastName(), request.birthDate(),
                nationalId, request.phone(), request.address().toEntity());
        Customer saved = customers.save(customer);

        events.publishEvent(new CustomerRegistered(saved.getId(), userId));
        return CustomerResponse.from(saved);
    }

    public CustomerResponse getMyProfile(Long userId) {
        return customers.findByUserId(userId)
                .map(CustomerResponse::from)
                .orElseThrow(() -> new ResourceNotFoundException("Profil client", "utilisateur " + userId));
    }

    @Transactional
    @Audited(action = "CUSTOMER_PROFILE_UPDATE", target = "'user:' + #userId")

    public CustomerResponse updateMyProfile(Long userId, UpdateCustomerRequest request) {
        Customer customer = customers.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Profil client", "utilisateur " + userId));
        // Pas de save() : le dirty checking enregistre les changements au commit
        customer.updateContact(request.phone(), request.address().toEntity());
        return CustomerResponse.from(customer);
    }

    public CustomerResponse findById(Long id) {
        return CustomerResponse.from(getOrThrow(id));
    }

    public PageResponse<CustomerResponse> findAll(KycStatus status, Pageable pageable) {
        Page<Customer> page = (status == null)
                ? customers.findAll(pageable)
                : customers.findByKycStatus(status, pageable);
        return PageResponse.from(page.map(CustomerResponse::from));
    }

    @Transactional
    @Audited(action = "KYC_APPROVE", target = "'customer:' + #id")
    public CustomerResponse approveKyc(Long id, String reviewer) {
        Customer customer = getOrThrow(id);
        customer.approve(reviewer);
        events.publishEvent(new KycApproved(customer.getId()));
        return CustomerResponse.from(customer);
    }

    @Transactional
    @Audited(action = "KYC_REJECT", target = "'customer:' + #id", details = "'reason=' + #reason")
    public CustomerResponse rejectKyc(Long id, String reviewer, String reason) {
        Customer customer = getOrThrow(id);
        customer.reject(reviewer, reason);
        return CustomerResponse.from(customer);
    }

    private Customer getOrThrow(Long id) {
        return customers.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Client", String.valueOf(id)));
    }
}
