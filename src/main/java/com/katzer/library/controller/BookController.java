package com.katzer.library.controller;

import com.katzer.library.dto.BookDTO;
import com.katzer.library.dto.CreateBookDTO;
import com.katzer.library.entity.Author;
import com.katzer.library.entity.Book;
import com.katzer.library.entity.Category;
import com.katzer.library.service.AuthorService;
import com.katzer.library.service.BookService;
import com.katzer.library.service.CategoryService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/books")
public class BookController {

    private final BookService bookService;
    private final AuthorService authorService;
    private final CategoryService categoryService;

    public BookController(BookService bookService, AuthorService authorService, CategoryService categoryService) {
        this.bookService = bookService;
        this.authorService = authorService;
        this.categoryService = categoryService;
    }

    @GetMapping
    public ResponseEntity<List<BookDTO>> getAllBooks() {
        List<BookDTO> bookDTOs = bookService.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(bookDTOs);
    }

    @GetMapping("/search")
    public ResponseEntity<List<BookDTO>> searchBooks(@RequestParam String title) {
        List<BookDTO> bookDTOs = bookService.findByTitleContaining(title).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(bookDTOs);
    }

    @GetMapping("/available")
    public ResponseEntity<List<BookDTO>> getAvailableBooks() {
        List<BookDTO> bookDTOs = bookService.findAvailableBooks().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(bookDTOs);
    }

    @GetMapping("/{id}")
    public ResponseEntity<BookDTO> getBookById(@PathVariable Long id) {
        Optional<Book> book = bookService.findById(id);
        return book.map(value -> ResponseEntity.ok(convertToDTO(value)))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<BookDTO> createBook(@Valid @RequestBody CreateBookDTO createBookDTO) {
        Optional<Author> author = authorService.findById(createBookDTO.getAuthorId());
        Optional<Category> category = categoryService.findById(createBookDTO.getCategoryId());
        if (author.isEmpty() || category.isEmpty()) {
            return ResponseEntity.badRequest().build();
        }
        Book saved = bookService.createBookWithAuthorAndCategory(createBookDTO, author.get(), category.get());
        return ResponseEntity.status(HttpStatus.CREATED).body(convertToDTO(saved));
    }

    @PutMapping("/{id}")
    public ResponseEntity<BookDTO> updateBook(@PathVariable Long id,
                                              @Valid @RequestBody CreateBookDTO createBookDTO) {
        Optional<Book> existing = bookService.findById(id);
        if (existing.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        Optional<Author> author = authorService.findById(createBookDTO.getAuthorId());
        Optional<Category> category = categoryService.findById(createBookDTO.getCategoryId());
        if (author.isEmpty() || category.isEmpty()) {
            return ResponseEntity.badRequest().build();
        }
        Book book = existing.get();
        book.setTitle(createBookDTO.getTitle());
        book.setIsbn(createBookDTO.getIsbn());
        book.setPublicationDate(createBookDTO.getPublicationDate());
        book.setAvailableCopies(createBookDTO.getAvailableCopies());
        book.setAuthor(author.get());
        book.setCategory(category.get());
        return ResponseEntity.ok(convertToDTO(bookService.save(book)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteBook(@PathVariable Long id) {
        if (bookService.findById(id).isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        bookService.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    private BookDTO convertToDTO(Book book) {
        BookDTO dto = new BookDTO();
        dto.setId(book.getId());
        dto.setTitle(book.getTitle());
        dto.setIsbn(book.getIsbn());
        dto.setPublicationDate(book.getPublicationDate());
        dto.setAvailableCopies(book.getAvailableCopies());
        if (book.getAuthor() != null) {
            dto.setAuthorId(book.getAuthor().getId());
            dto.setAuthorName(book.getAuthor().getFirstName() + " " + book.getAuthor().getLastName());
        }
        if (book.getCategory() != null) {
            dto.setCategoryId(book.getCategory().getId());
            dto.setCategoryName(book.getCategory().getName());
        }
        return dto;
    }
}
