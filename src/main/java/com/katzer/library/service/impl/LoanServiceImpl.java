package com.katzer.library.service.impl;

import com.katzer.library.entity.Book;
import com.katzer.library.entity.Loan;
import com.katzer.library.entity.LoanStatus;
import com.katzer.library.repository.BookRepository;
import com.katzer.library.repository.LoanRepository;
import com.katzer.library.service.LoanService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class LoanServiceImpl implements LoanService {

    private final LoanRepository loanRepository;
    private final BookRepository bookRepository;

    public LoanServiceImpl(LoanRepository loanRepository, BookRepository bookRepository) {
        this.loanRepository = loanRepository;
        this.bookRepository = bookRepository;
    }

    @Override
    public List<Loan> findAll() {
        return loanRepository.findAll();
    }

    @Override
    public Optional<Loan> findById(Long id) {
        return loanRepository.findById(id);
    }

    @Override
    public Loan save(Loan loan) {
        return loanRepository.save(loan);
    }

    @Override
    public Optional<Loan> update(Long id, LocalDateTime dueDate, LoanStatus status) {
        Optional<Loan> opt = loanRepository.findById(id);
        if (opt.isEmpty()) {
            return Optional.empty();
        }
        Loan loan = opt.get();
        if (dueDate != null) {
            loan.setDueDate(dueDate);
        }
        if (status != null) {
            if (loan.getStatus() == LoanStatus.ACTIVE && status == LoanStatus.RETURNED) {
                loan.setStatus(LoanStatus.RETURNED);
                loan.setReturnDate(LocalDateTime.now());
                Book book = loan.getBook();
                book.setAvailableCopies(book.getAvailableCopies() + 1);
                bookRepository.save(book);
            } else {
                loan.setStatus(status);
            }
        }
        return Optional.of(loanRepository.save(loan));
    }

    @Override
    public void deleteById(Long id) {
        loanRepository.deleteById(id);
    }

    @Override
    public List<Loan> findByUserId(Long userId) {
        return loanRepository.findByUserId(userId);
    }

    @Override
    public List<Loan> findByStatus(LoanStatus status) {
        return loanRepository.findByStatus(status);
    }
}
