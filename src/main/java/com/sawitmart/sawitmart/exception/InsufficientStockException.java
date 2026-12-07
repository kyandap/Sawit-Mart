package com.sawitmart.sawitmart.exception;

/**
 * Exception yang dilempar ketika stok produk tidak mencukupi
 * untuk memenuhi permintaan transaksi atau pembaruan stok.
 */
public class InsufficientStockException extends RuntimeException {

    /**
     * Membuat instance InsufficientStockException dengan pesan kesalahan tertentu.
     *
     * @param message pesan detail mengenai kekurangan stok
     */
    public InsufficientStockException(String message) {
        super(message);
    }
}