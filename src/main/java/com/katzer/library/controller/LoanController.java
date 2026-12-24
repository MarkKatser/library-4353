package com.katzer.library.controller;

import com.katzer.library.dto.LoanDTO;
import com.katzer.library.entity.Book;
import com.katzer.library.entity.Loan;
import com.katzer.library.entity.LoanStatus;
import com.katzer.library.entity.User;
import com.katzer.library.service.BookService;
import com.katzer.library.service.LoanService;
import com.katzer.library.service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/loans")
public class LoanController {

    private final LoanService loanService;
    private final BookService bookService;
    private final UserService userService;

    public LoanController(LoanService loanService, BookService bookService, UserService userService) {
        this.loanService = loanService;
        this.bookService = bookService;
        this.userService = userService;
    }

    @GetMapping
    public ResponseEntity<List<LoanDTO>> getAll() {
        return ResponseEntity.ok(loanService.findAll().stream().map(this::toDto).collect(Collectors.toList()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<LoanDTO> getById(@PathVariable Long id) {
        return loanService.findById(id)
                .map(l -> ResponseEntity.ok(toDto(l)))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<LoanDTO> create(@RequestBody Map<String, Long> body) {
        Long bookId = body.get("bookId");
        Long userId = body.get("userId");
        Optional<Book> book = bookService.findById(bookId);
        Optional<User> user = userService.findById(userId);
        if (book.isEmpty() || user.isEmpty()) {
            return ResponseEntity.badRequest().build();
        }
        if (book.get().getAvailableCopies() == null || book.get().getAvailableCopies() <= 0) {
            return ResponseEntity.badRequest().build();
        }
        Loan loan = new Loan();
        loan.setBook(book.get());
        loan.setUser(user.get());
        loan.setLoanDate(LocalDateTime.now());
        loan.setDueDate(LocalDateTime.now().plusDays(14));
        loan.setStatus(LoanStatus.ACTIVE);
        Book b = book.get();
        b.setAvailableCopies(b.getAvailableCopies() - 1);
        bookService.save(b);
        return ResponseEntity.status(HttpStatus.CREATED).body(toDto(loanService.save(loan)));
    }

    @PostMapping("/{id}/return")
    public ResponseEntity<LoanDTO> returnLoan(@PathVariable Long id) {
        Optional<Loan> opt = loanService.findById(id);
        if (opt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        Loan loan = opt.get();
        if (loan.getStatus() != LoanStatus.ACTIVE) {
            return ResponseEntity.badRequest().build();
        }
        loan.setStatus(LoanStatus.RETURNED);
        loan.setReturnDate(LocalDateTime.now());
        Book book = loan.getBook();
        book.setAvailableCopies(book.getAvailableCopies() + 1);
        bookService.save(book);
        return ResponseEntity.ok(toDto(loanService.save(loan)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<LoanDTO> update(@PathVariable Long id, @RequestBody LoanDTO dto) {
        Optional<Loan> opt = loanService.findById(id);
        if (opt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        Loan loan = opt.get();
        if (dto.getDueDate() != null) {
            loan.setDueDate(dto.getDueDate());
        }
        if (dto.getStatus() != null) {
            loan.setStatus(dto.getStatus());
        }
        return ResponseEntity.ok(toDto(loanService.save(loan)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        Optional<Loan> opt = loanService.findById(id);
        if (opt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        Loan loan = opt.get();
        if (loan.getStatus() == LoanStatus.ACTIVE && loan.getBook() != null) {
            Book book = loan.getBook();
            book.setAvailableCopies(book.getAvailableCopies() + 1);
            bookService.save(book);
        }
        loanService.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    private LoanDTO toDto(Loan loan) {
        LoanDTO dto = new LoanDTO();
        dto.setId(loan.getId());
        if (loan.getBook() != null) {
            dto.setBookId(loan.getBook().getId());
            dto.setBookTitle(loan.getBook().getTitle());
        }
        if (loan.getUser() != null) {
            dto.setUserId(loan.getUser().getId());
            dto.setUserEmail(loan.getUser().getEmail());
        }
        dto.setLoanDate(loan.getLoanDate());
        dto.setDueDate(loan.getDueDate());
        dto.setReturnDate(loan.getReturnDate());
        dto.setStatus(loan.getStatus());
        return dto;
    }
}
