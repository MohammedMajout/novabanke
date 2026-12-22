package com.novabank.novabank.transfer.service;

import com.novabank.novabank.shared.api.AccountInfo;
import com.novabank.novabank.shared.api.AccountLedger;
import com.novabank.novabank.shared.api.ParameterGateway;
import com.novabank.novabank.shared.audit.Audited;
import com.novabank.novabank.shared.dto.PageResponse;
import com.novabank.novabank.shared.exception.BusinessRuleException;
import com.novabank.novabank.shared.exception.ConflictException;
import com.novabank.novabank.shared.exception.ResourceNotFoundException;
import com.novabank.novabank.transfer.dto.CreateTransferRequest;
import com.novabank.novabank.transfer.dto.TransferResponse;
import com.novabank.novabank.transfer.entity.Transfer;
import com.novabank.novabank.transfer.entity.TransferDraft;
import com.novabank.novabank.transfer.entity.TransferStatus;
import com.novabank.novabank.transfer.repository.TransferRepository;
import com.novabank.novabank.transfer.risk.RiskEvaluator;
import com.novabank.novabank.transfer.risk.TransferContext;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@Transactional(readOnly = true)
public class TransferService {

    private static final String DAILY_LIMIT_KEY = "TRANSFER.DAILY_LIMIT";
    private static final List<TransferStatus> COUNTED_FOR_LIMIT =
            List.of(TransferStatus.PENDING_REVIEW, TransferStatus.COMPLETED);

    private final TransferRepository transfers;
    private final AccountLedger ledger;
    private final ParameterGateway parameters;
    private final RiskEvaluator riskEvaluator;

    public TransferService(TransferRepository transfers, AccountLedger ledger,
                           ParameterGateway parameters, RiskEvaluator riskEvaluator) {
        this.transfers = transfers;
        this.ledger = ledger;
        this.parameters = parameters;
        this.riskEvaluator = riskEvaluator;
    }

    @Transactional
    @Audited(action = "TRANSFER_CREATE",
            target = "#result != null ? #result.transfer().reference() : #idempotencyKey",
            details = "'from=' + #request.fromAccountNumber() + ', to=' + #request.toAccountNumber() + ', amount=' + #request.amount()")
    public TransferOutcome createTransfer(Long customerId, String idempotencyKey, CreateTransferRequest request) {
        // Un compte qui n'est pas le sien est présenté comme inexistant : on ne révèle pas son existence
        AccountInfo from = ledger.findByNumber(request.fromAccountNumber())
                .filter(account -> account.customerId().equals(customerId))
                .orElseThrow(() -> new ResourceNotFoundException("Compte source", request.fromAccountNumber()));
        AccountInfo to = ledger.findByNumber(request.toAccountNumber())
                .orElseThrow(() -> new ResourceNotFoundException("Compte destinataire", request.toAccountNumber()));
        BigDecimal amount = request.amount().setScale(2, RoundingMode.UNNECESSARY);

        // 1. Idempotence : cette clé a-t-elle déjà été utilisée par ce client ?
        Optional<Transfer> existing = transfers.findByFromCustomerIdAndIdempotencyKey(customerId, idempotencyKey);
        if (existing.isPresent()) {
            if (!existing.get().sameRequest(from.id(), to.id(), amount)) {
                throw new ConflictException("IDEMPOTENCY_KEY_REUSED",
                        "Cette clé d'idempotence a déjà été utilisée pour un autre virement");
            }
            return new TransferOutcome(TransferResponse.from(existing.get()), false);
        }

        // 2. Règles métier
        if (from.id().equals(to.id())) {
            throw new BusinessRuleException("SAME_ACCOUNT", "Les comptes source et destinataire sont identiques");
        }
        if (!from.currency().equals(to.currency())) {
            throw new BusinessRuleException("CURRENCY_MISMATCH", "Les deux comptes n'ont pas la même devise");
        }
        checkDailyLimit(customerId, amount);

        // 3. Évaluation du risque (Strategy)
        TransferDraft draft = new TransferDraft(customerId, idempotencyKey, from, to, amount, request.label());
        List<String> riskReasons = riskEvaluator.evaluate(
                new TransferContext(customerId, from.id(), to.id(), amount, LocalDateTime.now()));

        if (!riskReasons.isEmpty()) {
            Transfer held = transfers.save(Transfer.heldForReview(draft, String.join(", ", riskReasons)));
            return new TransferOutcome(TransferResponse.from(held), true);
        }

        // 4. Exécution : on enregistre le virement D'ABORD (la contrainte UNIQUE protège contre les doublons
        //    simultanés), puis on déplace l'argent dans la même transaction.
        Transfer transfer = transfers.save(Transfer.executed(draft));
        ledger.move(from.id(), to.id(), amount, transfer.getReference(), request.label());
        return new TransferOutcome(TransferResponse.from(transfer), true);
    }

    @Transactional
    @Audited(action = "TRANSFER_APPROVE", target = "'transfer:' + #id")
    public TransferResponse approve(Long id, String reviewer) {
        Transfer transfer = getForUpdate(id);   // verrou : deux analystes ne valident pas en même temps
        transfer.approve(reviewer);
        ledger.move(transfer.getFromAccountId(), transfer.getToAccountId(), transfer.getAmount(),
                transfer.getReference(), transfer.getLabel());
        return TransferResponse.from(transfer);
    }

    @Transactional
    @Audited(action = "TRANSFER_REJECT", target = "'transfer:' + #id", details = "'reason=' + #reason")

    public TransferResponse reject(Long id, String reviewer, String reason) {
        Transfer transfer = getForUpdate(id);
        transfer.reject(reviewer, reason);
        return TransferResponse.from(transfer);
    }

    public PageResponse<TransferResponse> findByCustomer(Long customerId, Pageable pageable) {
        Page<Transfer> page = transfers.findByFromCustomerId(customerId, pageable);
        return PageResponse.from(page.map(TransferResponse::from));
    }

    public PageResponse<TransferResponse> findAll(TransferStatus status, Pageable pageable) {
        Page<Transfer> page = (status == null) ? transfers.findAll(pageable) : transfers.findByStatus(status, pageable);
        return PageResponse.from(page.map(TransferResponse::from));
    }

    public TransferResponse findById(Long id) {
        return transfers.findById(id)
                .map(TransferResponse::from)
                .orElseThrow(() -> new ResourceNotFoundException("Virement", String.valueOf(id)));
    }

    private void checkDailyLimit(Long customerId, BigDecimal amount) {
        BigDecimal limit = parameters.getDecimal(DAILY_LIMIT_KEY);
        BigDecimal alreadySent = transfers.sumAmountSince(
                customerId, LocalDate.now().atStartOfDay(), COUNTED_FOR_LIMIT);
        if (alreadySent == null) {
            alreadySent = BigDecimal.ZERO;
        }
        if (alreadySent.add(amount).compareTo(limit) > 0) {
            throw new BusinessRuleException("DAILY_LIMIT_EXCEEDED",
                    "Plafond journalier dépassé (plafond : " + limit + ")");
        }
    }

    private Transfer getForUpdate(Long id) {
        return transfers.findByIdForUpdate(id)
                .orElseThrow(() -> new ResourceNotFoundException("Virement", String.valueOf(id)));
    }
}
