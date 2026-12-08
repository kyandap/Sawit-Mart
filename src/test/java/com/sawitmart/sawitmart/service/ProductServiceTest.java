package com.sawitmart.sawitmart.service;

import com.sawitmart.sawitmart.entity.Product;
import com.sawitmart.sawitmart.exception.InsufficientStockException;
import com.sawitmart.sawitmart.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Pengujian unit untuk {@link ProductService} meliputi operasi CRUD produk,
 * validasi input, pengurangan stok, serta sinkronisasi ke file teks.
 */
@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private ProductFileSyncService productFileSyncService;

    private ProductService productService;

    @BeforeEach
    void setUp() {
        productService = new ProductService(productRepository, productFileSyncService);
    }

    @Test
    void testCreateProductSuccessAndSyncsFile() {
        Product product = new Product("Minyak Goreng 1L", "Minyak Goreng", "Deskripsi", 18000.0, 20, "/img.jpg");
        when(productRepository.save(product)).thenReturn(product);
        when(productRepository.findAll()).thenReturn(List.of(product));

        Product saved = productService.createProduct(product);

        assertEquals("Minyak Goreng 1L", saved.getName());
        verify(productRepository, times(1)).save(product);
        verify(productFileSyncService, times(1)).exportProductsToFile(any());
    }

    @Test
    void testCreateProductNegativePriceThrowsException() {
        Product invalidProduct = new Product("Produk Error", "Kategori", "Deskripsi", -5000.0, 10, "/img.jpg");

        assertThrows(IllegalArgumentException.class, () -> productService.createProduct(invalidProduct));
        verify(productRepository, never()).save(any());
    }

    @Test
    void testReduceStockSuccess() {
        Product product = new Product("Margarin Sawit", "Margarin", "Deskripsi", 15000.0, 10, "/img.jpg");
        product.setId(1L);
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(productRepository.save(product)).thenReturn(product);
        when(productRepository.findAll()).thenReturn(List.of(product));

        Product updated = productService.reduceStock(1L, 4);

        assertEquals(6, updated.getStock());
        verify(productFileSyncService, times(1)).exportProductsToFile(any());
    }

    @Test
    void testReduceStockInsufficientThrowsException() {
        Product product = new Product("Margarin Sawit", "Margarin", "Deskripsi", 15000.0, 3, "/img.jpg");
        product.setId(1L);
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));

        assertThrows(InsufficientStockException.class, () -> productService.reduceStock(1L, 5));
    }
}