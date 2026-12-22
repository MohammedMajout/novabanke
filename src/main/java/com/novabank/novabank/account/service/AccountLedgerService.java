package com.novabank.novabank.account.service;

import com.novabank.novabank.account.entity.Account;
import com.novabank.novabank.account.entity.AccountMovement;
import com.novabank.novabank.account.entity.MovementType;
import com.novabank.novabank.account.repository.AccountMovementRepository;
import com.novabank.novabank.account.repository.AccountRepository;
import com.novabank.novabank.shared.api.AccountInfo;
import com.novabank.novabank.shared.api.AccountLedger;
import com.novabank.novabank.shared.exception.BusinessRuleException;
import com.novabank.novabank.shared.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Optional;

@Service
public class AccountLedgerService implements AccountLedger {
    private final AccountRepository accounts;
    private final AccountMovementRepository movements;

    public AccountLedgerService(AccountRepository accounts, AccountMovementRepository movements) {
        this.accounts = accounts;
        this.movements = movements;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<AccountInfo> findByNumber(String accountNumber) {
        return accounts.findByAccountNumber(accountNumber)
                .map(a -> new AccountInfo(a.getId(), a.getAccountNumber(), a.getCustomerId(), a.getCurrency()));
    }

    /** MANDATORY : refuse de s'exécuter hors transaction, pour qu'un virement ne soit jamais à moitié fait. */
    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public void move(Long fromAccountId, Long toAccountId, BigDecimal amount, String reference, String label) {
        if (fromAccountId.equals(toAccountId)) {
            throw new BusinessRuleException("SAME_ACCOUNT", "Les comptes source et destinataire sont identiques");
        }

        // Toujours verrouiller dans l'ordre croissant des identifiants : évite les deadlocks
        Account first = lockById(Math.min(fromAccountId, toAccountId));
        Account second = lockById(Math.max(fromAccountId, toAccountId));
        Account from = first.getId().equals(fromAccountId) ? first : second;
        Account to = (from == first) ? second : first;

        from.debit(amount);
        to.credit(amount);

        String suffix = (label == null || label.isBlank()) ? "" : " - " + label.trim();
        movements.save(new AccountMovement(from, MovementType.DEBIT, amount, from.getBalance(),
                "Virement vers " + to.getAccountNumber() + suffix, reference));
        movements.save(new AccountMovement(to, MovementType.CREDIT, amount, to.getBalance(),
                "Virement de " + from.getAccountNumber() + suffix, reference));
    }

    private Account lockById(Long id) {
        return accounts.findByIdForUpdate(id)
                .orElseThrow(() -> new ResourceNotFoundException("Compte", String.valueOf(id)));
    }

}
