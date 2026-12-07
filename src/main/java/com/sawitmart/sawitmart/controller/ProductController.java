package com.sawitmart.sawitmart.controller;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.sawitmart.sawitmart.entity.Product;
import com.sawitmart.sawitmart.entity.User;
import com.sawitmart.sawitmart.service.AuthService;
import com.sawitmart.sawitmart.service.ProductService;

import jakarta.servlet.http.HttpSession;

/**
 * Controller yang menangani pengelolaan produk oleh Admin (CRUD)
 * serta penyajian data katalog dan detail produk bagi Pelanggan.
 */
@Controller
public class ProductController {

    private final ProductService productService;
    private final AuthService authService;

    /**
     * Konstruktor dengan dependency injection untuk {@link ProductService} dan
     * {@link AuthService}.
     *
     * @param productService service pengelolaan produk
     * @param authService    service validasi autentikasi dan role
     */
    public ProductController(ProductService productService, AuthService authService) {
        this.productService = productService;
        this.authService = authService;
    }

    // ==================== BAGIAN ADMIN (CRUD PRODUK) ====================

    /**
     * Menampilkan halaman kelola produk admin beserta daftar produk dan form tambah
     * produk.
     *
     * @param keyword kata kunci pencarian opsional
     * @param session session HTTP untuk validasi hak akses admin
     * @param model   model untuk mengirim data ke template {@code admin/products}
     * @return nama template {@code admin/products} atau redirect jika bukan admin
     */
    @GetMapping("/admin/products")
    public String listAdminProducts(
            @RequestParam(value = "keyword", required = false) String keyword,
            HttpSession session,
            Model model) {
        if (!isAuthorizedAdmin(session)) {
            return "redirect:/login";
        }

        List<Product> products = (keyword != null && !keyword.isBlank())
                ? productService.searchProducts(keyword)
                : productService.getAllProducts();

        model.addAttribute("products", products);
        model.addAttribute("productForm", new Product());
        model.addAttribute("isEdit", false);
        model.addAttribute("keyword", keyword);
        return "admin/products";
    }

    /**
     * Menampilkan form edit produk untuk produk tertentu berdasarkan ID pada
     * halaman kelola produk admin.
     *
     * @param id                 ID produk yang akan diedit
     * @param session            session HTTP untuk validasi hak akses admin
     * @param model              model untuk mengirim data produk ke template
     * @param redirectAttributes atribut flash jika produk tidak ditemukan
     * @return nama template {@code admin/products} atau redirect
     */
    @GetMapping("/admin/products/edit/{id}")
    public String showEditProductForm(
            @PathVariable("id") Long id,
            HttpSession session,
            Model model,
            RedirectAttributes redirectAttributes) {
        if (!isAuthorizedAdmin(session)) {
            return "redirect:/login";
        }

        try {
            Product existingProduct = productService.getProductById(id);
            model.addAttribute("products", productService.getAllProducts());
            model.addAttribute("productForm", existingProduct);
            model.addAttribute("isEdit", true);
            return "admin/products";
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/admin/products";
        }
    }

    /**
     * Menyimpan produk baru atau memperbarui data produk yang sudah ada.
     *
     * @param productForm        objek produk dari form HTML
     * @param session            session HTTP untuk validasi hak akses admin
     * @param redirectAttributes atribut flash untuk notifikasi berhasil atau gagal
     * @return redirect ke halaman kelola produk admin
     */
    @PostMapping("/admin/products/save")
    public String saveProduct(
            @ModelAttribute("productForm") Product productForm,
            HttpSession session,
            RedirectAttributes redirectAttributes) {
        if (!isAuthorizedAdmin(session)) {
            return "redirect:/login";
        }

        try {
            if (productForm.getId() == null) {
                productService.createProduct(productForm);
                redirectAttributes.addFlashAttribute("successMessage", "Produk berhasil ditambahkan.");
            } else {
                productService.updateProduct(productForm.getId(), productForm);
                redirectAttributes.addFlashAttribute("successMessage", "Produk berhasil diperbarui.");
            }
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }

        return "redirect:/admin/products";
    }

    /**
     * Menghapus produk berdasarkan ID.
     *
     * @param id                 ID produk yang akan dihapus
     * @param session            session HTTP untuk validasi hak akses admin
     * @param redirectAttributes atribut flash untuk notifikasi hasil penghapusan
     * @return redirect ke halaman kelola produk admin
     */
    @PostMapping("/admin/products/delete/{id}")
    public String deleteProduct(
            @PathVariable("id") Long id,
            HttpSession session,
            RedirectAttributes redirectAttributes) {
        if (!isAuthorizedAdmin(session)) {
            return "redirect:/login";
        }

        try {
            productService.deleteProduct(id);
            redirectAttributes.addFlashAttribute("successMessage", "Produk berhasil dihapus.");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }

        return "redirect:/admin/products";
    }

    // ==================== BAGIAN PELANGGAN (KATALOG & DETAIL) ====================

    /**
     * Menampilkan katalog produk pada halaman beranda pelanggan.
     *
     * @param keyword  kata kunci pencarian opsional
     * @param category filter kategori opsional
     * @param session  session HTTP pengguna
     * @param model    model untuk mengirim daftar produk ke template
     *                 {@code customer/home}
     * @return nama template {@code customer/home} atau redirect ke login
     */
    @GetMapping("/customer/home")
    public String showCustomerCatalog(
            @RequestParam(value = "keyword", required = false) String keyword,
            @RequestParam(value = "category", required = false) String category,
            HttpSession session,
            Model model) {
        if (!isLoggedIn(session)) {
            return "redirect:/login";
        }

        List<Product> products;
        if (keyword != null && !keyword.isBlank()) {
            products = productService.searchProducts(keyword);
        } else if (category != null && !category.isBlank()) {
            products = productService.getProductsByCategory(category);
        } else {
            products = productService.getAllProducts();
        }

        model.addAttribute("products", products);
        model.addAttribute("keyword", keyword);
        model.addAttribute("selectedCategory", category);
        return "customer/home";
    }

    /**
     * Menampilkan halaman detail untuk satu produk tertentu.
     *
     * @param id                 ID produk yang ingin dilihat
     * @param session            session HTTP pengguna
     * @param model              model untuk mengirim data produk ke template
     *                           {@code customer/product-detail}
     * @param redirectAttributes atribut flash jika produk tidak ditemukan
     * @return nama template {@code customer/product-detail} atau redirect
     */
    @GetMapping("/products/{id}")
    public String showProductDetail(
            @PathVariable("id") Long id,
            HttpSession session,
            Model model,
            RedirectAttributes redirectAttributes) {
        if (!isLoggedIn(session)) {
            return "redirect:/login";
        }

        try {
            Product product = productService.getProductById(id);
            model.addAttribute("product", product);
            return "customer/product-detail";
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/customer/home";
        }
    }

    /**
     * Memeriksa apakah pengguna pada session saat ini sudah login.
     *
     * @param session session HTTP
     * @return {@code true} jika sudah login
     */
    private boolean isLoggedIn(HttpSession session) {
        return session.getAttribute(AuthController.SESSION_USER) != null;
    }

    /**
     * Memeriksa apakah pengguna pada session saat ini adalah Admin.
     *
     * @param session session HTTP
     * @return {@code true} jika pengguna memiliki role ADMIN
     */
    private boolean isAuthorizedAdmin(HttpSession session) {
        User loggedInUser = (User) session.getAttribute(AuthController.SESSION_USER);
        return authService.isAdmin(loggedInUser);
    }
}