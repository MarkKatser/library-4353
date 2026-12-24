package com.katzer.library.repository;

import com.katzer.library.entity.Author;
import com.katzer.library.entity.Book;
import com.katzer.library.entity.Category;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DataJpaTest
@ActiveProfiles("test")
class BookRepositoryTest {

    @Autowired
    private BookRepository bookRepository;

    @Autowired
    private AuthorRepository authorRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    private Author author;
    private Category category;

    @BeforeEach
    void setUp() {
        bookRepository.deleteAll();
        authorRepository.deleteAll();
        categoryRepository.deleteAll();

        author = authorRepository.save(new Author("Лев", "Толстой"));
        category = categoryRepository.save(new Category("Художественная литература", "Романы"));

        Book book = new Book("Война и мир", "978-5-17-123456-7", LocalDate.of(1869, 1, 1), 5);
        book.setAuthor(author);
        book.setCategory(category);
        bookRepository.save(book);
    }

    @Test
    void findByIsbn_ShouldReturnBook() {
        Optional<Book> found = bookRepository.findByIsbn("978-5-17-123456-7");
        assertTrue(found.isPresent());
        assertEquals("Война и мир", found.get().getTitle());
    }

    @Test
    void findByTitleContainingIgnoreCase_ShouldReturnMatchingBooks() {
        List<Book> found = bookRepository.findByTitleContainingIgnoreCase("война");
        assertEquals(1, found.size());
        assertEquals("Война и мир", found.get(0).getTitle());
    }

    @Test
    void findByAuthorId_ShouldReturnAuthorBooks() {
        List<Book> found = bookRepository.findByAuthorId(author.getId());
        assertEquals(1, found.size());
        assertEquals(author.getId(), found.get(0).getAuthor().getId());
    }
}
