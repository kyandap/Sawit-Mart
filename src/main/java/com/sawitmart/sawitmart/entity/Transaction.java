package com.sawitmart.sawitmart.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Merepresentasikan transaksi pembelian pelanggan pada SawitMart.
 * Setiap transaksi memiliki satu pengguna dan dapat memiliki beberapa detail
 * produk.
 */
@Entity
@Table(name = "transactions")
public class Transaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "transaction_date", nullable = false)
    private LocalDateTime transactionDate;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal total;

    @Column(name = "payment_method", nullable = false, length = 30)
    private String paymentMethod;

    @Column(nullable = false, length = 30)
    private String status;

    @Column(name = "invoice_number", unique = true, length = 50)
    private String invoiceNumber;

    @OneToMany(
        mappedBy = "transaction",
        cascade = CascadeType.ALL,
        orphanRemoval = true
    )
    private List<TransactionDetail> details = new ArrayList<>();

    /**
     * Konstruktor default yang dibutuhkan oleh JPA.
     */
    public Transaction() {
        this.transactionDate = LocalDateTime.now();
        this.total = BigDecimal.ZERO;
        this.status = "PENDING";
    }

    /**
     * Membuat transaksi baru untuk pengguna tertentu.
     *
     * @param user          pengguna yang melakukan transaksi
     * @param paymentMethod metode pembayaran yang dipilih
     * @param invoiceNumber nomor invoice transaksi
     */
    public Transaction(User user, String paymentMethod, String invoiceNumber) {
        this();
        this.user = user;
        this.paymentMethod = paymentMethod;
        this.invoiceNumber = invoiceNumber;
    }

    /**
     * Menambahkan detail produk ke dalam transaksi.
     *
     * @param detail detail produk yang ditambahkan
     */
    public void addDetail(TransactionDetail detail) {
        details.add(detail);
        detail.setTransaction(this);

        if (detail.getSubtotal() != null) {
            total = total.add(detail.getSubtotal());
        }
    }

    /**
     * Menghapus detail produk dari transaksi.
     *
     * @param detail detail produk yang dihapus
     */
    public void removeDetail(TransactionDetail detail) {
        if (details.remove(detail)) {
            if (detail.getSubtotal() != null) {
                total = total.subtract(detail.getSubtotal());
            }
            detail.setTransaction(null);
        }
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public LocalDateTime getTransactionDate() {
        return transactionDate;
    }

    public void setTransactionDate(LocalDateTime transactionDate) {
        this.transactionDate = transactionDate;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public void setTotal(BigDecimal total) {
        this.total = total;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getInvoiceNumber() {
        return invoiceNumber;
    }

    public void setInvoiceNumber(String invoiceNumber) {
        this.invoiceNumber = invoiceNumber;
    }

    public List<TransactionDetail> getDetails() {
        return details;
    }

    public void setDetails(List<TransactionDetail> details) {
        this.details = details;
    }
}
