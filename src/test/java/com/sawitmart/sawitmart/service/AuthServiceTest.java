package com.sawitmart.sawitmart.service;

import com.sawitmart.sawitmart.entity.Admin;
import com.sawitmart.sawitmart.entity.Customer;
import com.sawitmart.sawitmart.entity.User;
import com.sawitmart.sawitmart.exception.InvalidLoginException;
import com.sawitmart.sawitmart.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

/**
 * Pengujian unit untuk {@link AuthService} meliputi hashing password,
 * autentikasi akun Admin dan Customer, serta validasi login gagal.
 */
@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    private AuthService authService;

    @BeforeEach
    void setUp() {
        authService = new AuthService(userRepository);
    }

    @Test
    void testAuthenticateAdminSuccess() {
        String hashedPassword = authService.hashPassword("admin123");
        Admin admin = new Admin("admin", hashedPassword, "Administrator");
        when(userRepository.findByUsername("admin")).thenReturn(Optional.of(admin));

        User result = authService.authenticate("admin", "admin123");

        assertNotNull(result);
        assertEquals("ADMIN", result.getRole());
        assertTrue(authService.isAdmin(result));
        assertFalse(authService.isCustomer(result));
    }

    @Test
    void testAuthenticateCustomerSuccess() {
        String hashedPassword = authService.hashPassword("customer123");
        Customer customer = new Customer("customer", hashedPassword, "Pelanggan Demo");
        when(userRepository.findByUsername("customer")).thenReturn(Optional.of(customer));

        User result = authService.authenticate("customer", "customer123");

        assertNotNull(result);
        assertEquals("CUSTOMER", result.getRole());
        assertTrue(authService.isCustomer(result));
        assertFalse(authService.isAdmin(result));
    }

    @Test
    void testAuthenticateWrongPasswordThrowsException() {
        String hashedPassword = authService.hashPassword("admin123");
        Admin admin = new Admin("admin", hashedPassword, "Administrator");
        when(userRepository.findByUsername("admin")).thenReturn(Optional.of(admin));

        assertThrows(InvalidLoginException.class, () -> authService.authenticate("admin", "passwordsalah"));
    }

    @Test
    void testAuthenticateBlankInputThrowsException() {
        assertThrows(InvalidLoginException.class, () -> authService.authenticate("", "admin123"));
    }
}