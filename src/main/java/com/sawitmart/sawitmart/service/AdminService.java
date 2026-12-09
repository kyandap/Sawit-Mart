package com.sawitmart.sawitmart.service;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AdminService {

    private final JdbcTemplate jdbcTemplate;

    public AdminService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // Menghitung jumlah seluruh produk
    public int getTotalProducts() {
        return jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM products",
            Integer.class
        );
    }

    // Menghitung jumlah seluruh transaksi
    public int getTotalTransactions() {
        return jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM transactions",
            Integer.class
        );
    }

    // Menghitung transaksi yang menunggu konfirmasi
    public int getPendingTransactions() {
        return jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM transactions WHERE status = 'PENDING'",
            Integer.class
        );
    }

    // Menghitung transaksi yang sudah selesai
    public int getCompletedTransactions() {
        return jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM transactions WHERE status = 'COMPLETED'",
            Integer.class
        );
    }

    // Mengambil seluruh transaksi
    public java.util.List<java.util.Map<String, Object>> getAllTransactions() {
        String sql = """
            SELECT
                t.id,
                t.invoice_number,
                u.name AS customer_name,
                t.transaction_date,
                t.total,
                t.payment_method,
                t.status
            FROM transactions t
            JOIN users u ON t.user_id = u.id
            ORDER BY t.transaction_date DESC
            """;

        return jdbcTemplate.queryForList(sql);
    }

    // Mengambil detail transaksi berdasarkan ID
    public java.util.List<java.util.Map<String, Object>> getTransactionDetails(Long id) {
        String sql = """
            SELECT
                p.name AS product_name,
                td.quantity,
                td.price,
                td.subtotal
            FROM transaction_details td
            JOIN products p ON td.product_id = p.id
            WHERE td.transaction_id = ?
            """;

        return jdbcTemplate.queryForList(sql, id);
    }


    // Mengonfirmasi transaksi dan mengurangi stok produk
    @Transactional
    public void confirmTransaction(Long transactionId) {

        // Ambil detail produk yang dibeli
        String detailSql = """
            SELECT product_id, quantity
            FROM transaction_details
            WHERE transaction_id = ?
            """;

        java.util.List<java.util.Map<String, Object>> details =
            jdbcTemplate.queryForList(detailSql, transactionId);

        if (details.isEmpty()) {
            throw new IllegalStateException(
                "Transaksi tidak memiliki detail produk."
            );
        }

        // Ubah status hanya jika masih PENDING
        String statusSql = """
            UPDATE transactions
            SET status = 'COMPLETED'
            WHERE id = ? AND status = 'PENDING'
            """;

        int updated = jdbcTemplate.update(statusSql, transactionId);

        if (updated == 0) {
            throw new IllegalStateException(
                "Transaksi sudah dikonfirmasi atau tidak ditemukan."
            );
        }

        // Kurangi stok setiap produk
        String stockSql = """
            UPDATE products
            SET stock = stock - ?
            WHERE id = ? AND stock >= ?
            """;

        for (java.util.Map<String, Object> item : details) {

            Long productId = ((Number) item.get("product_id")).longValue();
            int quantity = ((Number) item.get("quantity")).intValue();

            int stockUpdated = jdbcTemplate.update(
                stockSql,
                quantity,
                productId,
                quantity
            );

            if (stockUpdated == 0) {
                throw new IllegalStateException(
                    "Stok produk ID " + productId +
                    " tidak mencukupi. Konfirmasi dibatalkan."
                );
            }
        }
    }

}
