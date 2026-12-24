package com.katzer.library.repository;

import com.katzer.library.entity.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DataJpaTest
@ActiveProfiles("test")
class UserRepositoryTest {

    @Autowired
    private UserRepository userRepository;

    @BeforeEach
    void setUp() {
        userRepository.deleteAll();
        User user = new User();
        user.setEmail("test@library.com");
        user.setPassword("password123");
        user.setFirstName("Тест");
        user.setLastName("Пользователь");
        user.setCreatedAt(LocalDateTime.now());
        userRepository.save(user);
    }

    @Test
    void findByEmail_ShouldReturnUser() {
        Optional<User> found = userRepository.findByEmail("test@library.com");
        assertTrue(found.isPresent());
        assertEquals("Тест", found.get().getFirstName());
    }

    @Test
    void existsByEmail_ShouldReturnTrue() {
        assertTrue(userRepository.existsByEmail("test@library.com"));
    }
}
