package com.sawitmart.sawitmart.service;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.sawitmart.sawitmart.entity.Product;
import com.sawitmart.sawitmart.repository.ProductRepository;

/**
 * Service yang menangani sinkronisasi dua arah antara file {@code products.txt}
 * dengan tabel {@code products} pada database MySQL.
 */
@Service
public class ProductFileSyncService {

    private static final String HEADER = "# Format: name|category|price|stock|image|description";
    private final Path filePath;
    private final ProductRepository productRepository;

    /**
     * Konstruktor dengan lokasi file teks produk dan repository produk.
     *
     * @param filePathString    lokasi file produk (default: {@code products.txt})
     * @param productRepository repository produk untuk penyimpanan ke database
     */
    public ProductFileSyncService(
            @Value("${sawitmart.products.file:products.txt}") String filePathString,
            ProductRepository productRepository) {
        this.filePath = Paths.get(filePathString);
        this.productRepository = productRepository;
    }

    /**
     * Membaca daftar produk dari file {@code products.txt} lalu menyimpannya ke
     * database.
     * Baris kosong dan baris komentar (diawali {@code #}) akan dilewati.
     *
     * @return daftar produk yang berhasil diimpor ke database
     */
    public List<Product> importProductsFromFile() {
        List<Product> importedProducts = new ArrayList<>();
        if (!Files.exists(filePath)) {
            return importedProducts;
        }

        try (BufferedReader reader = Files.newBufferedReader(filePath, StandardCharsets.UTF_8)) {
            String line;
            while ((line = reader.readLine()) != null) {
                String trimmed = line.trim();
                if (trimmed.isEmpty() || trimmed.startsWith("#")) {
                    continue;
                }

                String[] parts = trimmed.split("\\|", -1);
                if (parts.length < 6) {
                    continue;
                }

                String name = parts[0].trim();
                String category = parts[1].trim();
                double price = Double.parseDouble(parts[2].trim());
                int stock = Integer.parseInt(parts[3].trim());
                String image = parts[4].trim();
                String description = parts[5].trim();

                Product product = new Product(name, category, description, price, stock, image);
                importedProducts.add(product);
            }

            if (!importedProducts.isEmpty()) {
                return new ArrayList<>(productRepository.saveAll(importedProducts));
            }
        } catch (IOException | NumberFormatException e) {
            throw new IllegalStateException("Gagal membaca data produk dari file " + filePath + ": " + e.getMessage(),
                    e);
        }

        return importedProducts;
    }

    /**
     * Menulis ulang seluruh data produk dari database ke dalam file
     * {@code products.txt}
     * agar isi file teks selalu sinkron dengan kondisi database terbaru.
     *
     * @param products daftar produk terbaru dari database
     */
    public void exportProductsToFile(List<Product> products) {
        try {
            if (filePath.getParent() != null) {
                Files.createDirectories(filePath.getParent());
            }

            try (BufferedWriter writer = Files.newBufferedWriter(filePath, StandardCharsets.UTF_8)) {
                writer.write(HEADER);
                writer.newLine();

                for (Product product : products) {
                    String line = String.join("|",
                            sanitize(product.getName()),
                            sanitize(product.getCategory()),
                            String.format(Locale.US, "%.2f", product.getPrice()),
                            String.valueOf(product.getStock()),
                            sanitize(product.getImage()),
                            sanitize(product.getDescription()));
                    writer.write(line);
                    writer.newLine();
                }
            }
        } catch (IOException e) {
            throw new IllegalStateException(
                    "Gagal menyinkronkan data produk ke file " + filePath + ": " + e.getMessage(), e);
        }
    }

    /**
     * Membersihkan karakter pemisah dan baris baru agar format file tetap rapi.
     *
     * @param value teks yang akan dibersihkan
     * @return teks aman untuk satu baris file {@code products.txt}
     */
    private String sanitize(String value) {
        if (value == null) {
            return "";
        }
        return value.replace("|", "/").replace("\r", " ").replace("\n", " ").trim();
    }
}