package com.sawitmart.sawitmart.exception;

/**
 * Exception yang dilempar ketika proses autentikasi gagal
 * karena username tidak ditemukan atau password tidak sesuai.
 */
public class InvalidLoginException extends RuntimeException {

    /**
     * Membuat instance InvalidLoginException dengan pesan kesalahan tertentu.
     *
     * @param message pesan detail kegagalan login
     */
    public InvalidLoginException(String message) {
        super(message);
    }
}