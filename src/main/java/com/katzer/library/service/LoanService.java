package com.katzer.library.service;

import com.katzer.library.entity.Loan;
import com.katzer.library.entity.LoanStatus;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface LoanService {
    List<Loan> findAll();

    Optional<Loan> findById(Long id);

    Loan save(Loan loan);

    Optional<Loan> update(Long id, LocalDateTime dueDate, LoanStatus status);

    void deleteById(Long id);

    List<Loan> findByUserId(Long userId);

    List<Loan> findByStatus(LoanStatus status);
}
