package com.sawitmart.sawitmart.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

import org.springframework.stereotype.Service;

import com.sawitmart.sawitmart.entity.Admin;
import com.sawitmart.sawitmart.entity.Customer;
import com.sawitmart.sawitmart.entity.User;
import com.sawitmart.sawitmart.exception.InvalidLoginException;
import com.sawitmart.sawitmart.repository.UserRepository;

/**
 * Service yang menangani logika autentikasi pengguna (login, hashing password,
 * serta validasi hak akses Admin dan Customer).
 */
@Service
public class AuthService {

    private final UserRepository userRepository;

    /**
     * Konstruktor dengan dependency injection untuk {@link UserRepository}.
     *
     * @param userRepository repository pengguna
     */
    public AuthService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /**
     * Memverifikasi kredensial pengguna berdasarkan username dan password mentah.
     * Password akan di-hash menggunakan SHA-256 sebelum dicocokkan dengan data di
     * database.
     *
     * @param username    username yang dimasukkan pengguna
     * @param rawPassword password asli yang dimasukkan pengguna
     * @return objek {@link User} ({@link Admin} atau {@link Customer}) yang
     *         berhasil login
     * @throws InvalidLoginException jika input kosong, username tidak ditemukan,
     *                               atau password salah
     */
    public User authenticate(String username, String rawPassword) {
        if (username == null || username.isBlank() || rawPassword == null || rawPassword.isBlank()) {
            throw new InvalidLoginException("Username dan password wajib diisi.");
        }

        User user = userRepository.findByUsername(username.trim())
                .orElseThrow(() -> new InvalidLoginException("Username atau password salah."));

        String hashedInput = hashPassword(rawPassword);
        if (!user.login(hashedInput)) {
            throw new InvalidLoginException("Username atau password salah.");
        }

        return user;
    }

    /**
     * Mengubah password mentah menjadi string hash heksadesimal menggunakan
     * algoritma SHA-256.
     *
     * @param rawPassword password mentah
     * @return hasil hash SHA-256 dalam format heksadesimal sepanjang 64 karakter
     */
    public String hashPassword(String rawPassword) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] encodedHash = digest.digest(rawPassword.getBytes(StandardCharsets.UTF_8));
            StringBuilder hexString = new StringBuilder();
            for (byte b : encodedHash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) {
                    hexString.append('0');
                }
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("Algoritma hashing SHA-256 tidak tersedia.", e);
        }
    }

    /**
     * Memeriksa apakah pengguna yang sedang login memiliki hak akses Admin.
     *
     * @param user objek pengguna dari session
     * @return {@code true} jika pengguna adalah Admin, {@code false} jika bukan
     */
    public boolean isAdmin(User user) {
        return user instanceof Admin || (user != null && "ADMIN".equalsIgnoreCase(user.getRole()));
    }

    /**
     * Memeriksa apakah pengguna yang sedang login memiliki hak akses Customer.
     *
     * @param user objek pengguna dari session
     * @return {@code true} jika pengguna adalah Customer, {@code false} jika bukan
     */
    public boolean isCustomer(User user) {
        return user instanceof Customer || (user != null && "CUSTOMER".equalsIgnoreCase(user.getRole()));
    }
}