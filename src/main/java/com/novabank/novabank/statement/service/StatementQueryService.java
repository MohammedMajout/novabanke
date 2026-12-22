package com.novabank.novabank.statement.service;


import com.novabank.novabank.shared.exception.ResourceNotFoundException;
import com.novabank.novabank.statement.dto.StatementResponse;
import com.novabank.novabank.statement.repository.AccountStatementRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class StatementQueryService {
    private final AccountStatementRepository statements;

    public StatementQueryService(AccountStatementRepository statements) {
        this.statements = statements;
    }

    public List<StatementResponse> list(Long accountId) {
        return statements.findByAccountIdOrderByPeriodYearDescPeriodMonthDesc(accountId).stream()
                .map(StatementResponse::from).toList();
    }

    public StatementResponse get(Long accountId, int year, int month) {
        return statements.findByAccountIdAndPeriodYearAndPeriodMonth(accountId, year, month)
                .map(StatementResponse::from)
                .orElseThrow(() -> new ResourceNotFoundException("Relevé", accountId + "/" + year + "-" + month));
    }


}
