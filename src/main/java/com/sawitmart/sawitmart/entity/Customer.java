package com.sawitmart.sawitmart.entity;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

/**
 * Merepresentasikan pengguna dengan hak akses Pelanggan (Customer).
 * Merupakan subclass dari {@link User} yang dapat berbelanja dan melihat
 * riwayat transaksi.
 */
@Entity
@DiscriminatorValue("CUSTOMER")
public class Customer extends User {

    // Catatan integrasi: atribut transient Cart akan dihubungkan setelah class Cart
    // dari branch transaksi digabung.

    /**
     * Konstruktor default yang dibutuhkan oleh JPA.
     */
    public Customer() {
        super();
    }

    /**
     * Membuat objek Customer baru.
     *
     * @param username username pelanggan
     * @param password password terenkripsi (hash)
     * @param name     nama pelanggan
     */
    public Customer(String username, String password, String name) {
        super(username, password, name);
    }

    /**
     * Mengembalikan role khusus untuk akun pelanggan.
     *
     * @return string {@code "CUSTOMER"}
     */
    @Override
    public String getRole() {
        return "CUSTOMER";
    }

    /**
     * Representasi aksi pelanggan menambahkan produk ke keranjang.
     *
     * @param product produk yang akan ditambahkan
     * @return pesan aktivitas penambahan keranjang
     */
    public String addToCart(Product product) {
        return getName() + " menambahkan " + product.getName() + " ke keranjang.";
    }

    /**
     * Representasi aksi pelanggan melakukan checkout keranjang.
     *
     * @return pesan aktivitas checkout
     */
    public String checkout() {
        return getName() + " melakukan proses checkout.";
    }

    /**
     * Representasi aksi pelanggan melihat riwayat transaksi.
     *
     * @return pesan aktivitas riwayat transaksi
     */
    public String viewHistory() {
        return getName() + " melihat riwayat transaksi.";
    }
}