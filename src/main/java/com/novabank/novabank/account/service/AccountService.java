package com.novabank.novabank.account.service;

import com.novabank.novabank.account.dto.AccountResponse;
import com.novabank.novabank.account.dto.MovementResponse;
import com.novabank.novabank.account.entity.Account;
import com.novabank.novabank.account.entity.AccountMovement;
import com.novabank.novabank.account.entity.AccountType;
import com.novabank.novabank.account.entity.MovementType;
import com.novabank.novabank.account.repository.AccountMovementRepository;
import com.novabank.novabank.account.repository.AccountRepository;
import com.novabank.novabank.shared.api.KycGateway;
import com.novabank.novabank.shared.audit.Audited;
import com.novabank.novabank.shared.dto.PageResponse;
import com.novabank.novabank.shared.exception.BusinessRuleException;
import com.novabank.novabank.shared.exception.ResourceNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class AccountService {

    private static final Logger log = LoggerFactory.getLogger(AccountService.class);

    private final AccountRepository accounts;
    private final AccountMovementRepository movements;
    private final AccountFactory factory;
    private final KycGateway kycGateway;

    public AccountService(AccountRepository accounts, AccountMovementRepository movements,
                          AccountFactory factory, KycGateway kycGateway) {
        this.accounts = accounts;
        this.movements = movements;
        this.factory = factory;
        this.kycGateway = kycGateway;
    }

    // ----- Ouverture -----

    @Transactional
    @Audited(action = "ACCOUNT_OPEN", target = "'customer:' + #customerId", details = "'type=' + #type")
    public AccountResponse openAccount(Long customerId, AccountType type) {
        if (!kycGateway.isApproved(customerId)) {
            throw new BusinessRuleException("KYC_NOT_APPROVED", "Le dossier KYC du client n'est pas approuvé");
        }
        Account saved = accounts.save(factory.create(type, customerId));
        log.info("Compte {} ({}) ouvert pour le client {}", saved.getAccountNumber(), type, customerId);
        return AccountResponse.from(saved);
    }

    /** Appelé après le commit de l'approbation KYC : nouvelle transaction indépendante. */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    @Audited(action = "ACCOUNT_OPEN_AUTO", target = "'customer:' + #customerId")
    public void openFirstAccount(Long customerId) {
        if (accounts.existsByCustomerId(customerId)) {
            return;
        }
        openAccount(customerId, AccountType.CURRENT);
    }

    // ----- Consultation -----

    public List<AccountResponse> findByCustomer(Long customerId) {
        return accounts.findByCustomerIdOrderByIdAsc(customerId).stream()
                .map(AccountResponse::from)
                .toList();
    }

    public AccountResponse findById(Long id) {
        return AccountResponse.from(getOrThrow(id));
    }

    public PageResponse<MovementResponse> findMovements(Long accountId, Pageable pageable) {
        if (!accounts.existsById(accountId)) {
            throw new ResourceNotFoundException("Compte", String.valueOf(accountId));
        }
        return PageResponse.from(movements.findByAccountId(accountId, pageable).map(MovementResponse::from));
    }

    // ----- Opérations de guichet -----

    @Transactional
    @Audited(action = "ACCOUNT_DEPOSIT", target = "'account:' + #accountId", details = "'amount=' + #amount")
    public AccountResponse deposit(Long accountId, BigDecimal amount, String label) {
        Account account = getForUpdate(accountId);
        account.credit(amount);
        movements.save(new AccountMovement(account, MovementType.CREDIT, amount, account.getBalance(),
                defaultLabel(label, "Versement en agence"), null));
        return AccountResponse.from(account);
    }

    @Transactional
    @Audited(action = "ACCOUNT_WITHDRAW", target = "'account:' + #accountId", details = "'amount=' + #amount")
    public AccountResponse withdraw(Long accountId, BigDecimal amount, String label) {
        Account account = getForUpdate(accountId);
        account.debit(amount);
        movements.save(new AccountMovement(account, MovementType.DEBIT, amount, account.getBalance(),
                defaultLabel(label, "Retrait en agence"), null));
        return AccountResponse.from(account);
    }

    // ----- Statut du compte -----

    @Transactional
    @Audited(action = "ACCOUNT_BLOCK", target = "'account:' + #accountId")
    public AccountResponse block(Long accountId) {
        Account account = getForUpdate(accountId);
        account.block();
        return AccountResponse.from(account);
    }

    @Transactional
    @Audited(action = "ACCOUNT_UNBLOCK", target = "'account:' + #accountId")
    public AccountResponse unblock(Long accountId) {
        Account account = getForUpdate(accountId);
        account.unblock();
        return AccountResponse.from(account);
    }

    @Transactional
    @Audited(action = "ACCOUNT_CLOSE", target = "'account:' + #accountId")

    public AccountResponse close(Long accountId) {
        Account account = getForUpdate(accountId);
        account.close();
        return AccountResponse.from(account);
    }

    // ----- Utilitaires -----

    private Account getOrThrow(Long id) {
        return accounts.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Compte", String.valueOf(id)));
    }

    private Account getForUpdate(Long id) {
        return accounts.findByIdForUpdate(id)
                .orElseThrow(() -> new ResourceNotFoundException("Compte", String.valueOf(id)));
    }

    private String defaultLabel(String label, String fallback) {
        return (label == null || label.isBlank()) ? fallback : label.trim();
    }


}
