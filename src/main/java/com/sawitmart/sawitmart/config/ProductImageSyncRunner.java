package com.sawitmart.sawitmart.config;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import com.sawitmart.sawitmart.entity.Product;
import com.sawitmart.sawitmart.service.ProductService;

/**
 * Komponen startup yang menyinkronkan data katalog dan path gambar produk
 * secara otomatis saat aplikasi Spring Boot dijalankan, sehingga tidak perlu
 * menjalankan query UPDATE manual di phpMyAdmin.
 */
@Component
@Order(10)
public class ProductImageSyncRunner implements CommandLineRunner {

    private final ProductService productService;

    /**
     * Struktur internal untuk menyimpan data bawaan katalog produk SawitMart.
     */
    private record DefaultProduct(
            String name,
            String category,
            double price,
            int stock,
            String description,
            String image) {
    }

    private static final Map<Long, DefaultProduct> DEFAULT_PRODUCTS = new LinkedHashMap<>();

    static {
        DEFAULT_PRODUCTS.put(1L, new DefaultProduct(
                "Bimoli Minyak Goreng Sawit 2 L",
                "Dapur",
                39000.0,
                14,
                "Minyak goreng sawit Bimoli kemasan pouch 2 liter untuk kebutuhan memasak sehari-hari.",
                "/images/Bimoli.jpg"));
        DEFAULT_PRODUCTS.put(2L, new DefaultProduct(
                "Sabun Batang Natural",
                "Perawatan",
                18000.0,
                22,
                "Sabun batang bernuansa natural untuk membersihkan dan melembapkan kulit sehari-hari.",
                "/images/Sabun.jpg"));
        DEFAULT_PRODUCTS.put(3L, new DefaultProduct(
                "Palmia Margarin Serbaguna 200 g",
                "Dapur",
                18000.0,
                25,
                "Margarin Palmia Serbaguna kemasan 200 gram, cocok untuk memasak dan membuat aneka hidangan.",
                "/images/Palmia.jpg"));
        DEFAULT_PRODUCTS.put(4L, new DefaultProduct(
                "Lilin Aromaterapi",
                "Rumah",
                49000.0,
                15,
                "Lilin dekoratif aroma lembut berbahan dasar palm wax yang ramah lingkungan.",
                "https://commons.wikimedia.org/wiki/Special:FilePath/Aromatic_candles.jpg?width=760"));
        DEFAULT_PRODUCTS.put(5L, new DefaultProduct(
                "Woshday Scalp Purifying Shampoo",
                "Perawatan",
                48000.0,
                19,
                "Sampo Woshday Scalp Purifying untuk membersihkan rambut dan kulit kepala secara lembut.",
                "/images/Sampo.jpg"));
        DEFAULT_PRODUCTS.put(6L, new DefaultProduct(
                "Deterjen Pakaian",
                "Rumah",
                28000.0,
                32,
                "Produk pembersih pakaian berbasis surfaktan ramah lingkungan untuk penggunaan harian.",
                "https://commons.wikimedia.org/wiki/Special:FilePath/Waschmittel.jpg?width=760"));
        DEFAULT_PRODUCTS.put(7L, new DefaultProduct(
                "Sabun Cuci Tangan",
                "Perawatan",
                34000.0,
                27,
                "Sabun cuci tangan lembut untuk menjaga kebersihan tangan sehari-hari.",
                "https://commons.wikimedia.org/wiki/Special:FilePath/Palmolive_soap.jpg?width=760"));
        DEFAULT_PRODUCTS.put(8L, new DefaultProduct(
                "Essenli Palm Sugar (Gula Aren) 350 g",
                "Makanan",
                28000.0,
                30,
                "Gula aren Essenli kemasan 350 gram untuk campuran minuman dan aneka makanan.",
                "/images/GulaAren.jpg"));
        DEFAULT_PRODUCTS.put(9L, new DefaultProduct(
                "SunCo Minyak Goreng Pouch",
                "Dapur",
                25000.0,
                18,
                "Minyak goreng SunCo kemasan pouch jernih dan praktis untuk memasak harian.",
                "/images/Sunco.jpg"));
        DEFAULT_PRODUCTS.put(10L, new DefaultProduct(
                "Losion Perawatan Kulit",
                "Perawatan",
                42000.0,
                24,
                "Losion tubuh untuk menjaga kelembapan dan kelembutan kulit sepanjang hari.",
                "https://commons.wikimedia.org/wiki/Special:FilePath/Lotion_02.jpg?width=760"));
    }

    /**
     * Konstruktor dengan dependency injection untuk {@link ProductService}.
     *
     * @param productService service pengelolaan data produk
     */
    public ProductImageSyncRunner(ProductService productService) {
        this.productService = productService;
    }

    /**
     * Menjalankan pengecekan dan perbaikan otomatis data produk serta path gambar
     * setiap kali aplikasi selesai melakukan booting.
     *
     * @param args argumen baris perintah saat aplikasi dijalankan
     */
    @Override
    public void run(String... args) {
        List<Product> existingProducts = productService.getAllProducts();

        if (existingProducts.isEmpty()) {
            for (DefaultProduct item : DEFAULT_PRODUCTS.values()) {
                try {
                    Product product = new Product();
                    product.setName(item.name());
                    product.setCategory(item.category());
                    product.setPrice(item.price());
                    product.setStock(item.stock());
                    product.setDescription(item.description());
                    product.setImage(item.image());
                    productService.createProduct(product);
                } catch (RuntimeException ignored) {
                    // Lewati jika terjadi kegagalan pada satu item agar startup tidak terhenti.
                }
            }
            return;
        }

        for (Product product : existingProducts) {
            DefaultProduct fallback = DEFAULT_PRODUCTS.get(product.getId());
            if (fallback != null && !isImageValid(product.getImage())) {
                try {
                    product.setName(fallback.name());
                    product.setCategory(fallback.category());
                    product.setPrice(fallback.price());
                    product.setDescription(fallback.description());
                    product.setImage(fallback.image());
                    productService.updateProduct(product.getId(), product);
                } catch (RuntimeException ignored) {
                    // Lewati jika terjadi kendala update agar aplikasi tetap berjalan.
                }
            }
        }
    }

    /**
     * Memeriksa apakah path gambar produk berupa URL eksternal yang valid
     * atau merujuk pada file lokal yang benar-benar tersedia di {@code static/}.
     *
     * @param imagePath nilai kolom {@code image} dari database
     * @return {@code true} jika gambar valid dan dapat ditampilkan
     */
    private boolean isImageValid(String imagePath) {
        if (imagePath == null || imagePath.isBlank()) {
            return false;
        }
        if (imagePath.startsWith("http://") || imagePath.startsWith("https://")) {
            return true;
        }
        String relativePath = imagePath.startsWith("/") ? imagePath.substring(1) : imagePath;
        return new ClassPathResource("static/" + relativePath).exists();
    }
}