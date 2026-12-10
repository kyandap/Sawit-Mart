# SawitMart — Marketplace Produk Olahan Kelapa Sawit

**SawitMart** adalah aplikasi perbelanjaan online berbasis web untuk katalog dan jual beli produk hasil olahan kelapa sawit. Proyek ini dikembangkan menggunakan **Java 17**, **Spring Boot 3**, **Thymeleaf**, dan **MySQL** untuk memenuhi tugas **UAS Praktikum Pemrograman Berorientasi Objek (PBO)**.

---

## Fitur Utama

### Autentikasi & Hak Akses

- Pengguna wajib login terlebih dahulu sebelum mengakses katalog, detail produk, keranjang, transaksi, maupun panel admin.
- Mendukung 2 peran pengguna: **Pelanggan (`CUSTOMER`)** dan **Admin (`ADMIN`)**.
- Validasi hak akses berbasis `HttpSession` dan penyimpanan kata sandi dalam bentuk hash.

### Fitur Pelanggan (Customer)

- **Beranda & Katalog Produk:** Menampilkan daftar produk terbaru dari database MySQL, dilengkapi pencarian, filter kategori, dan pengurutan harga.
- **Detail Produk:** Menampilkan informasi lengkap produk (nama, kategori, harga, stok tersedia, deskripsi, dan gambar) melalui rute `/customer/product-detail?id={id}` maupun `/products/{id}`.
- **Keranjang Belanja:** Berbasis `HttpSession` untuk menambahkan produk, mengubah jumlah item dengan validasi stok, dan menghapus item.
- **Checkout & Metode Pembayaran:** Menampilkan ringkasan item, subtotal, total pembayaran, dan pemilihan metode pembayaran simulasi (**Transfer Bank** atau **Cash on Delivery / COD**).
- **Riwayat Transaksi & Invoice:** Memantau status pesanan (`PENDING` / `COMPLETED`) di `/customer/transactions` (atau `/customer/history`) serta melihat detail transaksi dan nomor invoice.

### Fitur Admin

- **Dashboard Admin:** Menampilkan ringkasan data produk dan pesanan masuk.
- **Kelola Produk (CRUD):** Menambah, mengedit, mencari, dan menghapus produk yang langsung tersinkronisasi antara database MySQL dan file `products.txt`.
- **Daftar & Detail Transaksi:** Melihat pesanan pelanggan beserta rincian item dan total pembayaran.
- **Konfirmasi Pesanan:** Menerima pesanan pelanggan sehingga status berubah dari `PENDING` menjadi `COMPLETED`, stok produk berkurang, dan invoice tersedia di riwayat pelanggan.

### Fitur Otomatisasi & Sinkronisasi

- **Sinkronisasi Database ↔ `products.txt` (`ProductFileSyncService`):** Menjaga daftar produk di file `products.txt` tetap terhubung dan sinkron dengan tabel `products` di MySQL.
- **Inisialisasi Data Awal (`DataInitializer`):** Memastikan akun default dan data awal siap pakai saat aplikasi pertama kali dijalankan.
- **Auto-Sync Katalog & Gambar (`ProductImageSyncRunner`):** Memeriksa dan menyinkronkan katalog serta path gambar produk secara otomatis saat startup tanpa perlu menjalankan query `UPDATE` manual di phpMyAdmin.

---

## Penerapan Konsep OOP

Seluruh kriteria penilaian PBO diterapkan langsung pada source code proyek:

| Konsep OOP             | Implementasi di SawitMart                                                                                          |
| :--------------------- | :----------------------------------------------------------------------------------------------------------------- |
| **Abstraction**        | `abstract class User` sebagai parent class untuk seluruh pengguna sistem.                                          |
| **Inheritance**        | Class `Admin` dan `Customer` mewarisi (`extends`) class `User`.                                                    |
| **Encapsulation**      | Seluruh atribut entity/model bersifat `private` dengan akses melalui getter dan setter.                            |
| **Interface**          | Interface `PaymentMethod` dengan kontrak method `pay(double amount)`.                                              |
| **Polymorphism**       | Implementasi method `pay()` yang berbeda pada `TransferPayment` dan `CODPayment`.                                  |
| **Collection**         | Penggunaan `List`, `ArrayList`, `Set`, dan `Map` untuk katalog produk, keranjang belanja, dan rincian transaksi.   |
| **Exception Handling** | Custom exception (`InsufficientStockException`, `InvalidLoginException`) serta validasi stok, login, dan checkout. |
| **Javadoc**            | Dokumentasi Javadoc pada class, konstruktor, dan method utama.                                                     |

---

## Teknologi yang Digunakan

- **Bahasa Pemrograman:** Java 17
- **Framework Backend:** Spring Boot 3 (Spring Web, Spring Data JPA)
- **Template Engine & Frontend:** Thymeleaf, HTML5, CSS3 (Custom CSS), JavaScript
- **Database:** MySQL (`sawitmart_db`)
- **Build Tool:** Apache Maven (`mvnw`)
- **Version Control:** Git & GitHub

---

## Struktur Proyek

```text
SawitMart/
├── database/
│   └── sawitmart_db.sql                 # Skema dan data awal database MySQL
├── src/main/java/com/sawitmart/sawitmart/
│   ├── config/
│   │   ├── DataInitializer.java         # Inisialisasi akun & data awal
│   │   └── ProductImageSyncRunner.java  # Auto-sync katalog & path gambar saat startup
│   ├── controller/
│   │   ├── AdminController.java         # Dashboard & konfirmasi transaksi admin
│   │   ├── AuthController.java          # Login, logout, dan validasi session
│   │   ├── ProductController.java       # CRUD produk admin, katalog & detail pelanggan
│   │   └── TransactionController.java   # Keranjang, checkout, riwayat & detail transaksi
│   ├── entity/
│   │   ├── Admin.java
│   │   ├── Cart.java
│   │   ├── CartItem.java
│   │   ├── Customer.java
│   │   ├── Invoice.java
│   │   ├── Product.java
│   │   ├── Transaction.java
│   │   ├── TransactionDetail.java
│   │   └── User.java
│   ├── exception/
│   │   ├── InsufficientStockException.java
│   │   └── InvalidLoginException.java
│   ├── payment/
│   │   ├── CODPayment.java
│   │   ├── PaymentMethod.java
│   │   └── TransferPayment.java
│   ├── repository/
│   │   ├── ProductRepository.java
│   │   ├── TransactionRepository.java
│   │   └── UserRepository.java
│   ├── service/
│   │   ├── AuthService.java
│   │   ├── CartService.java
│   │   ├── ProductFileSyncService.java  # Sinkronisasi database MySQL <-> products.txt
│   │   ├── ProductService.java
│   │   └── TransactionService.java
│   └── SawitmartApplication.java
├── src/main/resources/
│   ├── static/                          # CSS, JS, dan gambar produk (/images)
│   ├── templates/                       # login.html, customer/*, admin/*
│   └── application.properties
├── products.txt                         # Daftar produk yang tersinkronisasi dengan database
├── pom.xml
└── README.md
```

---

## Struktur Database (`sawitmart_db`)

Database menggunakan 4 tabel utama (keranjang belanja dikelola menggunakan `HttpSession`):

1. **`users`** — Menyimpan data akun `ADMIN` dan `CUSTOMER` (`id`, `username`, `password`, `name`, `role`).
2. **`products`** — Menyimpan katalog produk (`id`, `name`, `category`, `description`, `price`, `stock`, `image`).
3. **`transactions`** — Menyimpan header transaksi (`id`, `user_id`, `transaction_date`, `total`, `payment_method`, `status`, `invoice_number`).
4. **`transaction_details`** — Menyimpan rincian item pada tiap transaksi (`id`, `transaction_id`, `product_id`, `quantity`, `price`, `subtotal`).

---

## Alur Aplikasi

1. Pengguna masuk melalui halaman `/login` menggunakan akun **Pelanggan** atau **Admin**.
2. Pelanggan melihat katalog produk (`/customer/home`), membuka detail produk, dan memasukkan produk ke keranjang (`/customer/cart`).
3. Pelanggan melakukan checkout (`/customer/checkout`) dan memilih metode pembayaran (`TRANSFER` atau `COD`).
4. Transaksi tersimpan di MySQL dengan status `PENDING` dan tampil pada riwayat pelanggan (`/customer/transactions`) serta daftar pesanan Admin.
5. Admin login, meninjau transaksi masuk, lalu mengonfirmasi pesanan.
6. Status transaksi berubah menjadi `COMPLETED`, stok produk otomatis berkurang, dan invoice dapat dilihat pada riwayat transaksi pelanggan.

---

## Cara Menjalankan Aplikasi

### 1. Prasyarat

- **JDK 17** atau lebih baru
- **MySQL Server** (XAMPP / MySQL Workbench)
- **Git**

### 2. Setup Database

1. Jalankan MySQL Server.
2. Buat database `sawitmart_db` lalu import file `database/sawitmart_db.sql` melalui phpMyAdmin atau MySQL Workbench.
3. Sesuaikan konfigurasi koneksi database pada `src/main/resources/application.properties`:
   ```properties
   spring.datasource.url=jdbc:mysql://localhost:3306/sawitmart_db
   spring.datasource.username=root
   spring.datasource.password=
   ```
4. Tidak perlu menjalankan query update tambahan; `DataInitializer` dan `ProductImageSyncRunner` akan menyinkronkan data akun, katalog, path gambar, dan `products.txt` secara otomatis saat aplikasi dijalankan.

### 3. Jalankan Aplikasi

Buka terminal pada folder root proyek, lalu jalankan:

- **Windows (PowerShell / CMD):**
  ```powershell
  .\mvnw.cmd spring-boot:run
  ```
- **macOS / Linux:**
  ```bash
  ./mvnw spring-boot:run
  ```

### 4. Akses di Browser

Buka browser dan kunjungi:

```text
http://localhost:8080
```

### Akun Pengujian

| Peran         | Username   | Password      |
| :------------ | :--------- | :------------ |
| **Pelanggan** | `customer` | `customer123` |
| **Admin**     | `admin`    | `admin123`    |

---

## Tim Pengembang

| Anggota                   | Peran                      | Tanggung Jawab Utama                                                                                                     |
| :------------------------ | :------------------------- | :----------------------------------------------------------------------------------------------------------------------- |
| **As-Sajadah Khaira**     | UI/UX & Frontend Developer | Desain UI/UX, halaman login, beranda, katalog, detail produk, dan integrasi tampilan.                                    |
| **Najahal Khaira**        | Backend Developer          | Class `User`, `Admin`, `Customer`, `Product`, autentikasi, validasi role, dan CRUD produk.                               |
| **Raisa Fahira**          | Transaction Developer      | Class `Cart`, `CartItem`, `Transaction`, `TransactionDetail`, `PaymentMethod`, keranjang, checkout, dan riwayat/invoice. |
| **Kyandaru Annisa Putri** | Database & Admin Developer | Perancangan ERD & MySQL, Spring Data JPA, dashboard admin, dan pengelolaan/konfirmasi transaksi.                         |
