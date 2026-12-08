package com.sawitmart.sawitmart.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import com.sawitmart.sawitmart.entity.Admin;
import com.sawitmart.sawitmart.entity.Customer;
import com.sawitmart.sawitmart.repository.ProductRepository;
import com.sawitmart.sawitmart.repository.UserRepository;
import com.sawitmart.sawitmart.service.AuthService;
import com.sawitmart.sawitmart.service.ProductFileSyncService;

/**
 * Inisialisasi data awal aplikasi saat Spring Boot dijalankan.
 * Mengisi akun default ({@code admin} dan {@code customer}) serta memuat
 * katalog produk awal dari {@code products.txt} ke database MySQL jika tabel
 * masih kosong.
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final AuthService authService;
    private final ProductFileSyncService productFileSyncService;

    /**
     * Konstruktor dengan dependency injection untuk repository dan service terkait.
     *
     * @param userRepository         repository pengguna
     * @param productRepository      repository produk
     * @param authService            service autentikasi untuk hashing password
     * @param productFileSyncService service sinkronisasi file produk
     */
    public DataInitializer(
            UserRepository userRepository,
            ProductRepository productRepository,
            AuthService authService,
            ProductFileSyncService productFileSyncService) {
        this.userRepository = userRepository;
        this.productRepository = productRepository;
        this.authService = authService;
        this.productFileSyncService = productFileSyncService;
    }

    /**
     * Menjalankan proses seeding akun default dan sinkronisasi produk saat startup.
     *
     * @param args argumen baris perintah aplikasi
     */
    @Override
    public void run(String... args) {
        seedDefaultUsers();
        seedInitialProducts();
    }

    /**
     * Membuat akun bawaan Admin dan Customer jika belum tersedia di database.
     */
    private void seedDefaultUsers() {
        if (!userRepository.existsByUsername("admin")) {
            Admin admin = new Admin(
                    "admin",
                    authService.hashPassword("admin123"),
                    "Administrator");
            userRepository.save(admin);
        }

        if (!userRepository.existsByUsername("customer")) {
            Customer customer = new Customer(
                    "customer",
                    authService.hashPassword("customer123"),
                    "Pelanggan Demo");
            userRepository.save(customer);
        }
    }

    /**
     * Mengimpor produk dari {@code products.txt} apabila tabel {@code products}
     * masih kosong.
     * Jika database sudah berisi produk, file {@code products.txt} diperbarui
     * mengikuti database.
     */
    private void seedInitialProducts() {
        if (productRepository.count() == 0) {
            productFileSyncService.importProductsFromFile();
        } else {
            productFileSyncService.exportProductsToFile(productRepository.findAll());
        }
    }
}