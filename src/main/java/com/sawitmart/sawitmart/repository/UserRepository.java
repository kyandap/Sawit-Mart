package com.sawitmart.sawitmart.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.sawitmart.sawitmart.entity.User;

/**
 * Repository Spring Data JPA untuk mengakses data pengguna pada tabel
 * {@code users}.
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    /**
     * Mencari data pengguna berdasarkan username.
     *
     * @param username username yang dicari
     * @return {@link Optional} berisi objek {@link User} ({@code Admin} atau
     *         {@code Customer}) jika ditemukan
     */
    Optional<User> findByUsername(String username);

    /**
     * Memeriksa apakah username sudah terdaftar di database.
     *
     * @param username username yang ingin diperiksa
     * @return {@code true} jika username sudah ada, {@code false} jika belum
     */
    boolean existsByUsername(String username);
}