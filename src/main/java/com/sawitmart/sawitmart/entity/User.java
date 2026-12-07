package com.sawitmart.sawitmart.entity;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorColumn;
import jakarta.persistence.DiscriminatorType;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.Table;

/**
 * Abstract parent class yang merepresentasikan pengguna dalam sistem SawitMart.
 * Menerapkan konsep Abstraction dan Inheritance dengan pemetaan ke tabel
 * {@code users}.
 */
@Entity
@Table(name = "users")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "role", discriminatorType = DiscriminatorType.STRING, length = 20)
public abstract class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String username;

    @Column(nullable = false, length = 255)
    private String password;

    @Column(nullable = false, length = 100)
    private String name;

    /**
     * Konstruktor default yang dibutuhkan oleh JPA.
     */
    protected User() {
    }

    /**
     * Konstruktor untuk inisialisasi data dasar pengguna.
     *
     * @param username username unik untuk login
     * @param password password yang sudah di-hash
     * @param name     nama lengkap pengguna
     */
    protected User(String username, String password, String name) {
        this.username = username;
        this.password = password;
        this.name = name;
    }

    /**
     * Memverifikasi kecocokan password hash saat pengguna melakukan login.
     *
     * @param hashedPassword password hasil hashing yang dimasukkan pengguna
     * @return {@code true} jika password cocok, {@code false} jika tidak
     */
    public boolean login(String hashedPassword) {
        return this.password != null && this.password.equals(hashedPassword);
    }

    /**
     * Menghasilkan pesan status ketika pengguna keluar dari sistem.
     *
     * @return pesan konfirmasi logout
     */
    public String logout() {
        return "User " + this.username + " berhasil logout.";
    }

    /**
     * Mengembalikan peran (role) pengguna, diimplementasikan oleh masing-masing
     * subclass.
     *
     * @return nama role pengguna ({@code ADMIN} atau {@code CUSTOMER})
     */
    public abstract String getRole();

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}