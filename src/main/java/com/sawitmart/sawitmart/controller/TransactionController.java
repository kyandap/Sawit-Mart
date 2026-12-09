package com.sawitmart.sawitmart.controller;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.sawitmart.sawitmart.entity.Product;
import com.sawitmart.sawitmart.entity.Transaction;
import com.sawitmart.sawitmart.entity.User;
import com.sawitmart.sawitmart.service.ProductService;
import com.sawitmart.sawitmart.service.TransactionService;

import jakarta.servlet.http.HttpSession;

/**
 * Controller yang menangani keranjang belanja berbasis session, proses
 * checkout,
 * pemilihan metode pembayaran, serta riwayat transaksi dan detail invoice
 * pelanggan.
 */
@Controller
public class TransactionController {

    /** Kunci atribut session HTTP untuk menyimpan keranjang belanja pelanggan. */
    public static final String SESSION_CART = "shoppingCart";

    private final TransactionService transactionService;
    private final ProductService productService;

    /**
     * Konstruktor dengan dependency injection untuk {@link TransactionService}
     * dan {@link ProductService}.
     *
     * @param transactionService service pemrosesan transaksi dan riwayat pesanan
     * @param productService     service pengambilan data produk terbaru dari
     *                           database
     */
    public TransactionController(
            TransactionService transactionService,
            ProductService productService) {
        this.transactionService = transactionService;
        this.productService = productService;
    }

    /**
     * Mengambil map keranjang belanja dari session HTTP, atau membuat map baru
     * jika belum tersedia.
     *
     * @param session session HTTP aktif
     * @return map berisi pasangan ID produk dan jumlah pembelian
     */
    @SuppressWarnings("unchecked")
    private Map<Long, Integer> getCart(HttpSession session) {
        Map<Long, Integer> cart = (Map<Long, Integer>) session.getAttribute(SESSION_CART);
        if (cart == null) {
            cart = new LinkedHashMap<>();
            session.setAttribute(SESSION_CART, cart);
        }
        return cart;
    }

    /**
     * Mengambil objek pengguna yang sedang terautentikasi dari session HTTP.
     *
     * @param session session HTTP aktif
     * @return objek {@link User} jika sudah login, atau {@code null} jika belum
     */
    private User getLoggedInUser(HttpSession session) {
        return (User) session.getAttribute(AuthController.SESSION_USER);
    }

    /**
     * Membangun map objek {@link Product} beserta jumlah pembeliannya dari isi
     * keranjang session.
     *
     * @param cart map ID produk dan jumlahnya
     * @return map objek {@link Product} dan jumlah pembeliannya
     */
    private Map<Product, Integer> resolveCartItems(Map<Long, Integer> cart) {
        Map<Product, Integer> cartItems = new LinkedHashMap<>();
        for (Map.Entry<Long, Integer> item : cart.entrySet()) {
            try {
                Product product = productService.getProductById(item.getKey());
                cartItems.put(product, item.getValue());
            } catch (IllegalArgumentException e) {
                // Produk yang sudah dihapus dari database dilewati.
            }
        }
        return cartItems;
    }

    /**
     * Menghitung total harga keseluruhan dari daftar item di dalam keranjang.
     *
     * @param cartItems map objek produk dan jumlah pembeliannya
     * @return total harga belanja
     */
    private double calculateCartTotal(Map<Product, Integer> cartItems) {
        double total = 0;
        for (Map.Entry<Product, Integer> entry : cartItems.entrySet()) {
            total += entry.getKey().getPrice() * entry.getValue();
        }
        return total;
    }

    /**
     * Menampilkan halaman keranjang belanja pelanggan beserta total harganya.
     *
     * @param session session HTTP aktif
     * @param model   model untuk mengirim item keranjang dan total ke template
     *                {@code customer/cart}
     * @return nama template {@code customer/cart} atau redirect ke halaman login
     */
    @GetMapping("/customer/cart")
    public String showCart(HttpSession session, Model model) {
        if (getLoggedInUser(session) == null) {
            return "redirect:/login";
        }

        Map<Long, Integer> cart = getCart(session);
        Map<Product, Integer> cartItems = resolveCartItems(cart);
        double total = calculateCartTotal(cartItems);

        model.addAttribute("cartItems", cartItems);
        model.addAttribute("total", total);
        return "customer/cart";
    }

    /**
     * Menambahkan produk ke dalam keranjang belanja session setelah memvalidasi
     * stok.
     *
     * @param id                 ID produk yang akan ditambahkan
     * @param quantity           jumlah produk yang ditambahkan (default 1)
     * @param session            session HTTP aktif
     * @param redirectAttributes atribut flash untuk notifikasi berhasil atau gagal
     * @return redirect ke halaman keranjang belanja
     */
    @PostMapping("/customer/cart/add/{id}")
    public String addToCart(
            @PathVariable Long id,
            @RequestParam(defaultValue = "1") int quantity,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        if (getLoggedInUser(session) == null) {
            return "redirect:/login";
        }

        try {
            Product product = productService.getProductById(id);

            if (quantity <= 0) {
                throw new IllegalArgumentException("Jumlah produk harus lebih dari 0.");
            }

            Map<Long, Integer> cart = getCart(session);
            int newQuantity = cart.getOrDefault(id, 0) + quantity;

            if (newQuantity > product.getStock()) {
                throw new IllegalArgumentException("Jumlah melebihi stok produk yang tersedia.");
            }

            cart.put(id, newQuantity);
            session.setAttribute(SESSION_CART, cart);
            redirectAttributes.addFlashAttribute(
                    "successMessage", product.getName() + " berhasil ditambahkan ke keranjang.");

        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }

        return "redirect:/customer/cart";
    }

    /**
     * Memperbarui jumlah pembelian suatu produk di dalam keranjang belanja.
     *
     * @param id                 ID produk yang diubah jumlahnya
     * @param quantity           jumlah pembelian terbaru (jika <= 0 produk dihapus)
     * @param session            session HTTP aktif
     * @param redirectAttributes atribut flash untuk notifikasi
     * @return redirect ke halaman keranjang belanja
     */
    @PostMapping("/customer/cart/update/{id}")
    public String updateCart(
            @PathVariable Long id,
            @RequestParam int quantity,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        if (getLoggedInUser(session) == null) {
            return "redirect:/login";
        }

        Map<Long, Integer> cart = getCart(session);

        if (!cart.containsKey(id)) {
            redirectAttributes.addFlashAttribute("errorMessage", "Produk tidak ditemukan di keranjang.");
            return "redirect:/customer/cart";
        }

        if (quantity <= 0) {
            cart.remove(id);
            redirectAttributes.addFlashAttribute("successMessage", "Produk dihapus dari keranjang.");
        } else {
            try {
                Product product = productService.getProductById(id);

                if (quantity > product.getStock()) {
                    throw new IllegalArgumentException("Jumlah melebihi stok produk yang tersedia.");
                }

                cart.put(id, quantity);
                redirectAttributes.addFlashAttribute("successMessage", "Jumlah produk berhasil diperbarui.");

            } catch (RuntimeException e) {
                redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            }
        }

        session.setAttribute(SESSION_CART, cart);
        return "redirect:/customer/cart";
    }

    /**
     * Menghapus satu produk tertentu dari keranjang belanja session.
     *
     * @param id                 ID produk yang akan dihapus
     * @param session            session HTTP aktif
     * @param redirectAttributes atribut flash untuk notifikasi
     * @return redirect ke halaman keranjang belanja
     */
    @PostMapping("/customer/cart/remove/{id}")
    public String removeFromCart(
            @PathVariable Long id,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        if (getLoggedInUser(session) == null) {
            return "redirect:/login";
        }

        Map<Long, Integer> cart = getCart(session);
        cart.remove(id);
        session.setAttribute(SESSION_CART, cart);

        redirectAttributes.addFlashAttribute("successMessage", "Produk berhasil dihapus dari keranjang.");
        return "redirect:/customer/cart";
    }

    /**
     * Menampilkan halaman checkout beserta ringkasan produk, total belanja,
     * dan pilihan metode pembayaran.
     *
     * @param session session HTTP aktif
     * @param model   model untuk mengirim rincian keranjang ke template
     *                {@code customer/checkout}
     * @return nama template {@code customer/checkout} atau redirect jika belum
     *         login / keranjang kosong
     */
    @GetMapping("/customer/checkout")
    public String showCheckout(HttpSession session, Model model) {
        if (getLoggedInUser(session) == null) {
            return "redirect:/login";
        }

        Map<Long, Integer> cart = getCart(session);
        if (cart.isEmpty()) {
            return "redirect:/customer/cart";
        }

        Map<Product, Integer> cartItems = resolveCartItems(cart);
        double total = calculateCartTotal(cartItems);

        model.addAttribute("cart", cart);
        model.addAttribute("cartItems", cartItems);
        model.addAttribute("total", total);
        return "customer/checkout";
    }

    /**
     * Memproses checkout dari keranjang belanja menjadi transaksi baru di database
     * dengan status menunggu konfirmasi admin.
     *
     * @param paymentMethod      metode pembayaran yang dipilih ({@code TRANSFER}
     *                           atau {@code COD})
     * @param session            session HTTP aktif
     * @param redirectAttributes atribut flash untuk notifikasi berhasil atau gagal
     * @return redirect ke halaman riwayat transaksi jika berhasil, atau kembali ke
     *         keranjang jika gagal
     */
    @PostMapping("/customer/checkout")
    public String processCheckout(
            @RequestParam String paymentMethod,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        User user = getLoggedInUser(session);
        if (user == null) {
            return "redirect:/login";
        }

        Map<Long, Integer> cart = getCart(session);

        try {
            Transaction transaction = transactionService.checkout(user, cart, paymentMethod);

            cart.clear();
            session.setAttribute(SESSION_CART, cart);

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Checkout berhasil! Pesanan menunggu konfirmasi admin. Nomor referensi: "
                            + transaction.getInvoiceNumber());

            return "redirect:/customer/transactions";

        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/customer/cart";
        }
    }

    /**
     * Menampilkan halaman riwayat transaksi milik pelanggan yang sedang login.
     * Mendukung rute {@code /customer/transactions} maupun
     * {@code /customer/history}.
     *
     * @param session session HTTP aktif
     * @param model   model untuk mengirim daftar transaksi ke template
     *                {@code customer/transactions}
     * @return nama template {@code customer/transactions} atau redirect ke halaman
     *         login
     */
    @GetMapping({ "/customer/transactions", "/customer/history" })
    public String showTransactionHistory(HttpSession session, Model model) {
        User user = getLoggedInUser(session);
        if (user == null) {
            return "redirect:/login";
        }

        List<Transaction> transactions = transactionService.getTransactionHistory(user);
        model.addAttribute("transactions", transactions);
        return "customer/transactions";
    }

    /**
     * Menampilkan halaman detail transaksi dan invoice milik pelanggan tertentu.
     *
     * @param id                 ID transaksi yang ingin dilihat
     * @param session            session HTTP aktif
     * @param model              model untuk mengirim data transaksi ke template
     *                           {@code customer/transaction-detail}
     * @param redirectAttributes atribut flash jika akses ditolak atau transaksi
     *                           tidak ditemukan
     * @return nama template {@code customer/transaction-detail} atau redirect ke
     *         halaman riwayat
     */
    @GetMapping("/customer/transactions/{id}")
    public String showTransactionDetail(
            @PathVariable Long id,
            HttpSession session,
            Model model,
            RedirectAttributes redirectAttributes) {

        User user = getLoggedInUser(session);
        if (user == null) {
            return "redirect:/login";
        }

        try {
            Transaction transaction = transactionService.getTransactionById(id);

            if (!transaction.getUser().getId().equals(user.getId())) {
                redirectAttributes.addFlashAttribute("errorMessage", "Kamu tidak memiliki akses ke transaksi ini.");
                return "redirect:/customer/transactions";
            }

            model.addAttribute("transaction", transaction);
            return "customer/transaction-detail";

        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/customer/transactions";
        }
    }
}