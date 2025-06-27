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

    private User buildUser(
                           String firstName,
                           String lastName,
                           String email,
                           String rawPass,
                           String phoneNumber,
                           String company,
                           String address,
                           String city
    ) {
        User u = new User();
        u.setFirstName(firstName);
        u.setLastName(lastName);
        u.setEmail(email);
        // assume passwordEncoder.encode(rawPass) => "encoded:"+rawPass
        u.setPassword("encoded:" + rawPass);
        u.setPhoneNumber(phoneNumber);
        u.setCompany(company);
        u.setAddress(address);
        u.setCity(city);
        u.setRoleId(1L);
        return u;
    }

    @Test
    @Transactional
    void testFindByEmail_ReturnsUser() {
        // Arrange
        User user1 = buildUser("john","cena","johncena@gmail.com","123","1234567890","Yash","tower 1 maggarptta","Pune");

        userRepository.save(user1);

        // Act
        Optional<User> result = userRepository.findByEmail("johncena@gmail.com");

        // Assert
        assertTrue(result.isPresent());
        assertEquals("john", result.get().getFirstName());
    }

    @Test
    void testFindByEmail_UserNotFound() {
        Optional<User> result = userRepository.findByEmail("nonexistent@example.com");
        assertFalse(result.isPresent());
    }
}
