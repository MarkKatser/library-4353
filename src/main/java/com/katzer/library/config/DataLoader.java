package com.katzer.library.config;

import com.katzer.library.entity.Author;
import com.katzer.library.entity.Book;
import com.katzer.library.entity.Category;
import com.katzer.library.entity.User;
import com.katzer.library.repository.AuthorRepository;
import com.katzer.library.repository.BookRepository;
import com.katzer.library.repository.CategoryRepository;
import com.katzer.library.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Component
@Profile("!test")
public class DataLoader implements CommandLineRunner {

    private final AuthorRepository authorRepository;
    private final CategoryRepository categoryRepository;
    private final BookRepository bookRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public DataLoader(AuthorRepository authorRepository,
                      CategoryRepository categoryRepository,
                      BookRepository bookRepository,
                      UserRepository userRepository,
                      PasswordEncoder passwordEncoder) {
        this.authorRepository = authorRepository;
        this.categoryRepository = categoryRepository;
        this.bookRepository = bookRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (userRepository.count() > 0) {
            return;
        }

        Category fiction = categoryRepository.save(new Category("Художественная литература", "Романы, повести, рассказы"));
        Category science = categoryRepository.save(new Category("Научная литература", "Учебники, научные труды"));
        categoryRepository.save(new Category("История", "Исторические книги"));

        Author tolstoy = new Author("Лев", "Толстой");
        tolstoy.setBirthDate(LocalDate.of(1828, 9, 9));
        tolstoy.setBiography("Русский писатель и мыслитель");
        tolstoy = authorRepository.save(tolstoy);

        Author pushkin = new Author("Александр", "Пушкин");
        pushkin.setBirthDate(LocalDate.of(1799, 6, 6));
        pushkin.setBiography("Русский поэт, драматург и прозаик");
        pushkin = authorRepository.save(pushkin);

        Book warAndPeace = new Book("Война и мир", "978-5-17-123456-7", LocalDate.of(1869, 1, 1), 5);
        warAndPeace.setAuthor(tolstoy);
        warAndPeace.setCategory(fiction);
        bookRepository.save(warAndPeace);

        Book eugeneOnegin = new Book("Евгений Онегин", "978-5-17-123457-4", LocalDate.of(1833, 1, 1), 3);
        eugeneOnegin.setAuthor(pushkin);
        eugeneOnegin.setCategory(fiction);
        bookRepository.save(eugeneOnegin);

        Book physics = new Book("Основы физики", "978-5-17-999999-0", LocalDate.of(2020, 1, 1), 2);
        physics.setAuthor(tolstoy);
        physics.setCategory(science);
        bookRepository.save(physics);

        User admin = new User();
        admin.setEmail("admin@library.com");
        admin.setPassword(passwordEncoder.encode("password123"));
        admin.setFirstName("Администратор");
        admin.setLastName("Системы");
        admin.setCreatedAt(LocalDateTime.now());
        userRepository.save(admin);

        User librarian = new User();
        librarian.setEmail("librarian@library.com");
        librarian.setPassword(passwordEncoder.encode("password123"));
        librarian.setFirstName("Библиотекарь");
        librarian.setLastName("Главный");
        librarian.setCreatedAt(LocalDateTime.now());
        userRepository.save(librarian);

        User reader = new User();
        reader.setEmail("user@library.com");
        reader.setPassword(passwordEncoder.encode("password123"));
        reader.setFirstName("Пользователь");
        reader.setLastName("Иванов");
        reader.setCreatedAt(LocalDateTime.now());
        userRepository.save(reader);

        System.out.println("Тестовые данные загружены успешно!");
        System.out.println("Логин: admin@library.com / password123");
    }
}
