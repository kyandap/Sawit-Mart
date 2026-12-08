package com.sawitmart.sawitmart.service;

import com.sawitmart.sawitmart.entity.Product;
import com.sawitmart.sawitmart.entity.Transaction;
import com.sawitmart.sawitmart.entity.TransactionDetail;
import com.sawitmart.sawitmart.entity.User;
import com.sawitmart.sawitmart.repository.TransactionRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Service yang mengelola proses transaksi pembelian pelanggan SawitMart.
 */
@Service
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final ProductService productService;

    /**
     * Konstruktor dengan dependency injection.
     *
     * @param transactionRepository repository transaksi
     * @param productService service pengelolaan produk
     */
    public TransactionService(
            TransactionRepository transactionRepository,
            ProductService productService) {
        this.transactionRepository = transactionRepository;
        this.productService = productService;
    }

    /**
     * Memproses checkout pelanggan dan menyimpan transaksi.
     * Stok hanya diperiksa pada tahap checkout dan tidak dikurangi.
     * Pengurangan stok dilakukan oleh admin saat konfirmasi.
     *
     * @param user pengguna yang melakukan pembelian
     * @param cart keranjang berisi ID produk dan jumlah pembelian
     * @param paymentMethod metode pembayaran yang dipilih
     * @return transaksi yang berhasil disimpan
     */
    @Transactional
    public Transaction checkout(
            User user,
            Map<Long, Integer> cart,
            String paymentMethod) {

        if (user == null) {
            throw new IllegalArgumentException("Pengguna harus login terlebih dahulu.");
        }

        if (cart == null || cart.isEmpty()) {
            throw new IllegalArgumentException("Keranjang belanja masih kosong.");
        }

        if (paymentMethod == null || paymentMethod.isBlank()
                || paymentMethod.trim().length() > 30) {
            throw new IllegalArgumentException("Metode pembayaran tidak valid.");
        }

        String invoiceNumber = "INV-" + UUID.randomUUID()
                .toString().replace("-", "").toUpperCase();

        Transaction transaction = new Transaction(
                user,
                paymentMethod.trim(),
                invoiceNumber
        );

        for (Map.Entry<Long, Integer> item : cart.entrySet()) {
            Long productId = item.getKey();
            Integer quantity = item.getValue();

            if (productId == null) {
                throw new IllegalArgumentException("ID produk tidak valid.");
            }

            if (quantity == null || quantity <= 0) {
                throw new IllegalArgumentException("Jumlah pembelian harus lebih dari nol.");
            }

            Product product = productService.getProductById(productId);

            if (product.getStock() < quantity) {
                throw new IllegalArgumentException(
                        "Stok produk '" + product.getName()
                                + "' tidak mencukupi. Stok tersedia: "
                                + product.getStock()
                );
            }

            TransactionDetail detail = new TransactionDetail(product, quantity);
            transaction.addDetail(detail);
        }

        return transactionRepository.save(transaction);
    }

    /**
     * Mengambil seluruh riwayat transaksi milik pengguna.
     *
     * @param user pengguna yang ingin dilihat riwayat transaksinya
     * @return daftar transaksi pengguna
     */
    @Transactional(readOnly = true)
    public List<Transaction> getTransactionHistory(User user) {
        if (user == null) {
            throw new IllegalArgumentException("Pengguna tidak ditemukan.");
        }

        return transactionRepository.findByUserOrderByTransactionDateDesc(user);
    }

    /**
     * Mengambil transaksi berdasarkan ID.
     *
     * @param id ID transaksi
     * @return transaksi yang ditemukan
     */
    @Transactional(readOnly = true)
    public Transaction getTransactionById(Long id) {
        return transactionRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Transaksi dengan ID " + id + " tidak ditemukan."
                ));
    }

    /**
     * Mengambil transaksi berdasarkan nomor invoice.
     *
     * @param invoiceNumber nomor invoice
     * @return transaksi yang ditemukan
     */
    @Transactional(readOnly = true)
    public Transaction getTransactionByInvoice(String invoiceNumber) {
        return transactionRepository.findByInvoiceNumber(invoiceNumber)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Invoice " + invoiceNumber + " tidak ditemukan."
                ));
    }
}
