package com.sawitmart.sawitmart.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sawitmart.sawitmart.entity.Product;
import com.sawitmart.sawitmart.exception.InsufficientStockException;
import com.sawitmart.sawitmart.repository.ProductRepository;

/**
 * Service yang mengelola logika bisnis untuk katalog dan CRUD produk SawitMart,
 * sekaligus menjaga sinkronisasi data antara database MySQL dan file
 * {@code products.txt}.
 */
@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final ProductFileSyncService productFileSyncService;

    /**
     * Konstruktor dengan dependency injection untuk {@link ProductRepository}
     * dan {@link ProductFileSyncService}.
     *
     * @param productRepository      repository produk
     * @param productFileSyncService service sinkronisasi file {@code products.txt}
     */
    public ProductService(ProductRepository productRepository, ProductFileSyncService productFileSyncService) {
        this.productRepository = productRepository;
        this.productFileSyncService = productFileSyncService;
    }

    /**
     * Mengambil seluruh daftar produk yang tersedia di database.
     *
     * @return daftar produk dalam bentuk {@link ArrayList}
     */
    public List<Product> getAllProducts() {
        return new ArrayList<>(productRepository.findAll());
    }

    /**
     * Mengambil satu produk berdasarkan ID.
     *
     * @param id ID produk
     * @return objek {@link Product} yang ditemukan
     * @throws IllegalArgumentException jika produk dengan ID tersebut tidak
     *                                  ditemukan
     */
    public Product getProductById(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Produk dengan ID " + id + " tidak ditemukan."));
    }

    /**
     * Mencari produk berdasarkan kata kunci nama.
     * Jika kata kunci kosong, mengembalikan seluruh produk.
     *
     * @param keyword kata kunci pencarian
     * @return daftar produk hasil pencarian
     */
    public List<Product> searchProducts(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return getAllProducts();
        }
        return new ArrayList<>(productRepository.findByNameContainingIgnoreCase(keyword.trim()));
    }

    /**
     * Mengambil daftar produk berdasarkan kategori tertentu.
     *
     * @param category nama kategori produk
     * @return daftar produk pada kategori tersebut
     */
    public List<Product> getProductsByCategory(String category) {
        if (category == null || category.isBlank()) {
            return getAllProducts();
        }
        return new ArrayList<>(productRepository.findByCategoryIgnoreCase(category.trim()));
    }

    /**
     * Menambahkan produk baru ke database lalu menyinkronkan ke file
     * {@code products.txt}.
     *
     * @param product objek produk yang akan disimpan
     * @return produk yang berhasil disimpan
     */
    @Transactional
    public Product createProduct(Product product) {
        validateProduct(product);
        Product saved = productRepository.save(product);
        syncProductsToFile();
        return saved;
    }

    /**
     * Memperbarui data produk berdasarkan ID lalu menyinkronkan ke file
     * {@code products.txt}.
     *
     * @param id             ID produk yang ingin diperbarui
     * @param updatedProduct data produk terbaru
     * @return produk yang telah diperbarui
     */
    @Transactional
    public Product updateProduct(Long id, Product updatedProduct) {
        validateProduct(updatedProduct);
        Product existing = getProductById(id);

        existing.setName(updatedProduct.getName().trim());
        existing.setCategory(updatedProduct.getCategory().trim());
        existing.setDescription(updatedProduct.getDescription());
        existing.setPrice(updatedProduct.getPrice());
        existing.setStock(updatedProduct.getStock());
        existing.setImage(updatedProduct.getImage());

        Product saved = productRepository.save(existing);
        syncProductsToFile();
        return saved;
    }

    /**
     * Menghapus produk dari database berdasarkan ID lalu menyinkronkan ke file
     * {@code products.txt}.
     *
     * @param id ID produk yang akan dihapus
     */
    @Transactional
    public void deleteProduct(Long id) {
        Product existing = getProductById(id);
        productRepository.delete(existing);
        syncProductsToFile();
    }

    /**
     * Mengurangi stok produk ketika transaksi dikonfirmasi oleh admin,
     * kemudian menyinkronkan stok terbaru ke file {@code products.txt}.
     *
     * @param productId ID produk
     * @param quantity  jumlah barang yang dibeli (harus lebih dari 0)
     * @return produk dengan stok terbaru
     * @throws IllegalArgumentException   jika jumlah kurang dari atau sama dengan 0
     * @throws InsufficientStockException jika stok tidak mencukupi
     */
    @Transactional
    public Product reduceStock(Long productId, int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Jumlah pengurangan stok harus lebih dari 0.");
        }
        Product product = getProductById(productId);
        product.updateStock(-quantity);
        Product saved = productRepository.save(product);
        syncProductsToFile();
        return saved;
    }

    /**
     * Menyinkronkan seluruh produk dari database ke file {@code products.txt}.
     */
    private void syncProductsToFile() {
        productFileSyncService.exportProductsToFile(productRepository.findAll());
    }

    /**
     * Memvalidasi atribut wajib pada objek produk sebelum disimpan.
     *
     * @param product produk yang akan divalidasi
     */
    private void validateProduct(Product product) {
        if (product == null) {
            throw new IllegalArgumentException("Data produk tidak boleh kosong.");
        }
        if (product.getName() == null || product.getName().isBlank()) {
            throw new IllegalArgumentException("Nama produk wajib diisi.");
        }
        if (product.getCategory() == null || product.getCategory().isBlank()) {
            throw new IllegalArgumentException("Kategori produk wajib diisi.");
        }
        if (product.getPrice() < 0) {
            throw new IllegalArgumentException("Harga produk tidak boleh negatif.");
        }
        if (product.getStock() < 0) {
            throw new IllegalArgumentException("Stok produk tidak boleh negatif.");
        }
    }
}