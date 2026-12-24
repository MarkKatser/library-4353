package com.katzer.library.service;

import com.katzer.library.entity.Book;
import com.katzer.library.entity.Loan;
import com.katzer.library.entity.LoanStatus;
import com.katzer.library.repository.BookRepository;
import com.katzer.library.repository.LoanRepository;
import com.katzer.library.service.impl.LoanServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LoanServiceTest {

    @Mock
    private LoanRepository loanRepository;

    @Mock
    private BookRepository bookRepository;

    @InjectMocks
    private LoanServiceImpl loanService;

    private Book book;
    private Loan loan;

    @BeforeEach
    void setUp() {
        book = new Book("Основы физики", "978-5-17-999999-0", LocalDate.of(2020, 1, 1), 1);
        book.setId(3L);
        loan = new Loan();
        loan.setId(5L);
        loan.setBook(book);
        loan.setLoanDate(LocalDateTime.now());
        loan.setDueDate(LocalDateTime.now().plusDays(14));
        loan.setStatus(LoanStatus.ACTIVE);
    }

    @Test
    void update_WhenActiveToReturned_ShouldSetReturnDateAndRestoreCopy() {
        when(loanRepository.findById(5L)).thenReturn(Optional.of(loan));
        when(loanRepository.save(any(Loan.class))).thenAnswer(inv -> inv.getArgument(0));
        when(bookRepository.save(any(Book.class))).thenAnswer(inv -> inv.getArgument(0));

        Optional<Loan> result = loanService.update(5L, null, LoanStatus.RETURNED);

        assertTrue(result.isPresent());
        assertEquals(LoanStatus.RETURNED, result.get().getStatus());
        assertNotNull(result.get().getReturnDate());
        assertEquals(2, book.getAvailableCopies());
        verify(bookRepository).save(book);
    }

    @Test
    void update_WhenAlreadyReturned_ShouldNotAddCopyAgain() {
        loan.setStatus(LoanStatus.RETURNED);
        loan.setReturnDate(LocalDateTime.now());
        book.setAvailableCopies(2);
        when(loanRepository.findById(5L)).thenReturn(Optional.of(loan));
        when(loanRepository.save(any(Loan.class))).thenAnswer(inv -> inv.getArgument(0));

        Optional<Loan> result = loanService.update(5L, null, LoanStatus.RETURNED);

        assertTrue(result.isPresent());
        assertEquals(LoanStatus.RETURNED, result.get().getStatus());
        assertEquals(2, book.getAvailableCopies());
        verify(bookRepository, never()).save(any(Book.class));
    }
}
