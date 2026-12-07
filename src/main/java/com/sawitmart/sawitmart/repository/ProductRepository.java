package com.sawitmart.sawitmart.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.sawitmart.sawitmart.entity.Product;

/**
 * Repository Spring Data JPA untuk operasi CRUD pada tabel {@code products}.
 */
@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    /**
     * Mencari produk berdasarkan nama yang mengandung kata kunci tertentu (tidak
     * peka huruf besar/kecil).
     *
     * @param keyword kata kunci nama produk
     * @return daftar produk yang cocok
     */
    List<Product> findByNameContainingIgnoreCase(String keyword);

    /**
     * Mencari produk berdasarkan kategori tertentu (tidak peka huruf besar/kecil).
     *
     * @param category nama kategori produk
     * @return daftar produk dalam kategori tersebut
     */
    List<Product> findByCategoryIgnoreCase(String category);
}