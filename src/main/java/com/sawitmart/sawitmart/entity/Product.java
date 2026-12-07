package com.sawitmart.sawitmart.entity;

import com.sawitmart.sawitmart.exception.InsufficientStockException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Merepresentasikan entitas produk olahan kelapa sawit yang dijual pada
 * SawitMart.
 * Dipetakan ke tabel {@code products} pada database MySQL.
 */
@Entity
@Table(name = "products")
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String name;

    @Column(nullable = false, length = 100)
    private String category;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(nullable = false, columnDefinition = "DECIMAL(12,2)")
    private double price;

    @Column(nullable = false)
    private int stock;

    @Column(length = 255)
    private String image;

    /**
     * Konstruktor default yang dibutuhkan oleh JPA.
     */
    public Product() {
    }

    /**
     * Konstruktor lengkap untuk membuat objek produk baru.
     *
     * @param name        nama produk
     * @param category    kategori produk
     * @param description deskripsi produk
     * @param price       harga satuan produk
     * @param stock       jumlah stok awal
     * @param image       nama file atau URL gambar produk
     */
    public Product(String name, String category, String description, double price, int stock, String image) {
        this.name = name;
        this.category = category;
        this.description = description;
        this.price = price;
        this.stock = stock;
        this.image = image;
    }

    /**
     * Memperbarui jumlah stok produk. Gunakan nilai negatif untuk mengurangi stok
     * dan nilai positif untuk menambah stok.
     *
     * @param quantityChange perubahan jumlah stok (positif untuk tambah, negatif
     *                       untuk kurang)
     * @throws InsufficientStockException jika hasil pengurangan menyebabkan stok
     *                                    bernilai negatif
     */
    public void updateStock(int quantityChange) {
        int updatedStock = this.stock + quantityChange;
        if (updatedStock < 0) {
            throw new InsufficientStockException(
                    "Stok produk '" + this.name + "' tidak mencukupi. Tersisa: " + this.stock);
        }
        this.stock = updatedStock;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public int getStock() {
        return stock;
    }

    public void setStock(int stock) {
        this.stock = stock;
    }

    public String getImage() {
        return image;
    }

    public void setImage(String image) {
        this.image = image;
    }
}