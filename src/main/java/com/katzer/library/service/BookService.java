package com.katzer.library.service;

import com.katzer.library.dto.CreateBookDTO;
import com.katzer.library.entity.Author;
import com.katzer.library.entity.Book;
import com.katzer.library.entity.Category;

import java.util.List;
import java.util.Optional;

public interface BookService {
    List<Book> findAll();

    Optional<Book> findById(Long id);

    Book save(Book book);

    void deleteById(Long id);

    List<Book> findByTitleContaining(String title);

    List<Book> findByAuthorId(Long authorId);

    List<Book> findAvailableBooks();

    Optional<Book> findByIsbn(String isbn);

    List<Book> findOverdueBooks();

    Book createBookWithAuthorAndCategory(CreateBookDTO dto, Author author, Category category);
}
