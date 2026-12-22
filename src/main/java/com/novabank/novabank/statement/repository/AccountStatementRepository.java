package com.novabank.novabank.statement.repository;

import com.novabank.novabank.statement.entity.AccountStatement;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AccountStatementRepository extends JpaRepository<AccountStatement, Long> {

    boolean existsByAccountIdAndPeriodYearAndPeriodMonth(Long accountId, int year, int month);

    List<AccountStatement> findByAccountIdOrderByPeriodYearDescPeriodMonthDesc(Long accountId);

    Optional<AccountStatement> findByAccountIdAndPeriodYearAndPeriodMonth(Long accountId, int year, int month);
}
