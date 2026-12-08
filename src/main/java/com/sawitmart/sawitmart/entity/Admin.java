package com.sawitmart.sawitmart.entity;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

/**
 * Merepresentasikan pengguna dengan hak akses Administrator.
 * Merupakan subclass dari {@link User} yang mengelola produk dan mengonfirmasi
 * transaksi.
 */
@Entity
@DiscriminatorValue("ADMIN")
public class Admin extends User {

    /**
     * Konstruktor default yang dibutuhkan oleh JPA.
     */
    public Admin() {
        super();
    }

    /**
     * Membuat objek Admin baru.
     *
     * @param username username admin
     * @param password password terenkripsi (hash)
     * @param name     nama admin
     */
    public Admin(String username, String password, String name) {
        super(username, password, name);
    }

    /**
     * Mengembalikan role khusus untuk akun admin.
     *
     * @return string {@code "ADMIN"}
     */
    @Override
    public String getRole() {
        return "ADMIN";
    }

    /**
     * Menandakan otorisasi admin untuk mengelola katalog produk.
     *
     * @return pesan aktivitas pengelolaan produk
     */
    public String manageProduct() {
        return "Admin " + getName() + " memiliki akses penuh untuk mengelola katalog produk.";
    }

    /**
     * Menandakan otorisasi admin untuk mengonfirmasi transaksi pelanggan.
     *
     * @return pesan aktivitas konfirmasi transaksi
     */
    public String confirmTransaction() {
        return "Admin " + getName() + " mengonfirmasi transaksi pelanggan.";
    }
}