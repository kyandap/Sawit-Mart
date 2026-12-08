package com.sawitmart.sawitmart.repository;

import com.sawitmart.sawitmart.entity.Transaction;
import com.sawitmart.sawitmart.entity.TransactionDetail;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository Spring Data JPA untuk mengakses detail transaksi.
 */
@Repository
public interface TransactionDetailRepository extends JpaRepository<TransactionDetail, Long> {

    /**
     * Mengambil seluruh detail produk dari suatu transaksi.
     *
     * @param transaction transaksi yang dicari
     * @return daftar detail transaksi
     */
    List<TransactionDetail> findByTransaction(Transaction transaction);
}
