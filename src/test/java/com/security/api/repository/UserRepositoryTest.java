package com.security.api.repository;

import com.security.api.entity.Role;
import com.security.api.entity.User;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
class UserRepositoryTest {

    @Autowired
    private UserRepository userRepository;

    @Test
    @Transactional
    void testFindByEmail_ReturnsUser() {
        // Arrange
        User user = new User();
     //   user.setId(UUID.randomUUID());
        user.setFirstName("Alice");
        user.setLastName("Wonderland");
        user.setEmail("alice@example.com");
        user.setPassword("secret");
        user.setRole(Role.USER);
        userRepository.save(user);

        // Act
        Optional<User> result = userRepository.findByEmail("alice@example.com");

        // Assert
        assertTrue(result.isPresent());
        assertEquals("Alice", result.get().getFirstName());
    }

    @Test
    void testFindByEmail_UserNotFound() {
        Optional<User> result = userRepository.findByEmail("nonexistent@example.com");
        assertFalse(result.isPresent());
    }
}
