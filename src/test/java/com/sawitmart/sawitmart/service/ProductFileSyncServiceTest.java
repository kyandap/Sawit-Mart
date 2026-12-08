package com.sawitmart.sawitmart.service;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import static org.mockito.ArgumentMatchers.anyList;
import org.mockito.Mock;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;

import com.sawitmart.sawitmart.entity.Product;
import com.sawitmart.sawitmart.repository.ProductRepository;

/**
 * Pengujian unit untuk {@link ProductFileSyncService} guna memastikan pembacaan
 * dan penulisan file {@code products.txt} berjalan akurat.
 */
@ExtendWith(MockitoExtension.class)
class ProductFileSyncServiceTest {

    @Mock
    private ProductRepository productRepository;

    @TempDir
    Path tempDir;

    @Test
    void testExportAndImportProductsFile() throws Exception {
        Path tempFile = tempDir.resolve("products-test.txt");
        ProductFileSyncService syncService = new ProductFileSyncService(tempFile.toString(), productRepository);

        List<Product> sampleProducts = List.of(
                new Product("Minyak Sawit 1L", "Minyak Goreng", "Minyak berkualitas", 18000.0, 25,
                        "/images/minyak.jpg"));

        syncService.exportProductsToFile(sampleProducts);
        assertTrue(Files.exists(tempFile));

        when(productRepository.saveAll(anyList())).thenAnswer(invocation -> invocation.getArgument(0));
        List<Product> imported = syncService.importProductsFromFile();

        assertEquals(1, imported.size());
        assertEquals("Minyak Sawit 1L", imported.get(0).getName());
        assertEquals(18000.0, imported.get(0).getPrice());
        assertEquals(25, imported.get(0).getStock());
    }
}