
package com.sawitmart.sawitmart.repository;

import com.sawitmart.sawitmart.entity.Transaction;
import com.sawitmart.sawitmart.entity.User;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository Spring Data JPA untuk mengakses data transaksi.
 */
@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    /**
     * Mengambil riwayat transaksi milik pengguna tertentu.
     *
     * @param user pengguna yang dicari
     * @return daftar transaksi pengguna
     */
    List<Transaction> findByUserOrderByTransactionDateDesc(User user);

    /**
     * Mengambil transaksi beserta detail dan produk di dalamnya.
     *
     * @param id ID transaksi
     * @return transaksi beserta rincian produk jika ditemukan
     */
    @Override
    @EntityGraph(attributePaths = {"details", "details.product"})
    Optional<Transaction> findById(Long id);

    /**
     * Mencari transaksi berdasarkan nomor invoice.
     *
     * @param invoiceNumber nomor invoice
     * @return transaksi jika ditemukan
     */
    Optional<Transaction> findByInvoiceNumber(String invoiceNumber);

    /**
     * Mengambil transaksi berdasarkan status.
     *
     * @param status status transaksi
     * @return daftar transaksi dengan status tersebut
     */
    List<Transaction> findByStatus(String status);
}