package com.sawitmart.sawitmart.controller;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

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
 * serta penyajian katalog dan detail produk bagi Pelanggan yang sudah login.
 */
@Controller
public class ProductController {

    private final ProductService productService;
    private final AuthService authService;

    /**
     * Konstruktor dengan dependency injection untuk {@link ProductService}
     * dan {@link AuthService}.
     *
     * @param productService service pengelolaan data produk
     * @param authService    service validasi autentikasi dan hak akses role
     */
    public ProductController(ProductService productService, AuthService authService) {
        this.productService = productService;
        this.authService = authService;
    }

    // ==================== BAGIAN ADMIN (CRUD PRODUK) ====================

    /**
     * Menampilkan halaman kelola produk admin beserta daftar produk dan
     * form penambahan produk baru.
     *
     * @param keyword kata kunci pencarian produk (opsional)
     * @param session session HTTP untuk validasi hak akses admin
     * @param model   model untuk mengirim data produk ke template
     *                {@code admin/products}
     * @return nama template {@code admin/products} atau redirect ke halaman login
     *         jika bukan admin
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
     * Menampilkan form edit untuk satu produk tertentu berdasarkan ID
     * pada halaman kelola produk admin.
     *
     * @param id                 ID produk yang akan diubah
     * @param session            session HTTP untuk validasi hak akses admin
     * @param model              model untuk mengirim data produk ke template
     *                           {@code admin/products}
     * @param redirectAttributes atribut flash jika produk tidak ditemukan
     * @return nama template {@code admin/products} atau redirect jika bukan admin /
     *         produk tidak ditemukan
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
     * @param productForm        objek produk yang dikirim dari form HTML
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
     * Menghapus produk dari sistem berdasarkan ID yang diberikan.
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
     * Menampilkan katalog produk terbaru dari database pada halaman beranda
     * pelanggan.
     * Pengguna wajib login terlebih dahulu sebelum dapat mengakses halaman ini.
     *
     * @param keyword  kata kunci pencarian produk (opsional)
     * @param category filter kategori produk (opsional)
     * @param session  session HTTP untuk validasi status login dan jumlah keranjang
     * @param model    model untuk mengirim daftar produk ke template
     *                 {@code customer/home}
     * @return nama template {@code customer/home} atau redirect ke halaman login
     *         jika belum login
     */
    @GetMapping("/customer/home")
    public String showCustomerCatalog(
            @RequestParam(value = "keyword", required = false) String keyword,
            @RequestParam(value = "category", required = false) String category,
            HttpSession session,
            Model model) {
        User currentUser = getLoggedInUser(session);
        if (currentUser == null) {
            return "redirect:/login";
        }

        List<Product> allProducts = productService.getAllProducts();
        Set<String> categories = new LinkedHashSet<>();
        for (Product p : allProducts) {
            if (p.getCategory() != null && !p.getCategory().isBlank()) {
                categories.add(p.getCategory());
            }
        }

        List<Product> products;
        if (keyword != null && !keyword.isBlank()) {
            products = productService.searchProducts(keyword);
        } else if (category != null && !category.isBlank()) {
            products = productService.getProductsByCategory(category);
        } else {
            products = allProducts;
        }

        model.addAttribute("products", products);
        model.addAttribute("categories", categories);
        model.addAttribute("keyword", keyword);
        model.addAttribute("selectedCategory", category);
        model.addAttribute("currentUser", currentUser);
        model.addAttribute("cartCount", getCartCount(session));
        return "customer/home";
    }

    /**
     * Menampilkan halaman detail untuk satu produk tertentu menggunakan
     * query parameter {@code id} (contoh: {@code /customer/product-detail?id=1}).
     *
     * @param id                 ID produk yang ingin ditampilkan detailnya
     * @param session            session HTTP untuk validasi status login pengguna
     * @param model              model untuk mengirim data produk ke template
     *                           {@code customer/product-detail}
     * @param redirectAttributes atribut flash jika produk tidak ditemukan
     * @return nama template {@code customer/product-detail} atau redirect jika
     *         belum login / ID tidak valid
     */
    @GetMapping("/customer/product-detail")
    public String showCustomerProductDetail(
            @RequestParam(value = "id", required = false) Long id,
            HttpSession session,
            Model model,
            RedirectAttributes redirectAttributes) {
        User currentUser = getLoggedInUser(session);
        if (currentUser == null) {
            return "redirect:/login";
        }
        if (id == null) {
            return "redirect:/customer/home";
        }
        return renderProductDetail(id, currentUser, session, model, redirectAttributes);
    }

    /**
     * Menampilkan halaman detail untuk satu produk tertentu menggunakan
     * path variable {@code id} (contoh: {@code /products/1}).
     *
     * @param id                 ID produk yang ingin ditampilkan detailnya
     * @param session            session HTTP untuk validasi status login pengguna
     * @param model              model untuk mengirim data produk ke template
     *                           {@code customer/product-detail}
     * @param redirectAttributes atribut flash jika produk tidak ditemukan
     * @return nama template {@code customer/product-detail} atau redirect jika
     *         belum login / produk tidak ditemukan
     */
    @GetMapping("/products/{id}")
    public String showProductDetail(
            @PathVariable("id") Long id,
            HttpSession session,
            Model model,
            RedirectAttributes redirectAttributes) {
        User currentUser = getLoggedInUser(session);
        if (currentUser == null) {
            return "redirect:/login";
        }
        return renderProductDetail(id, currentUser, session, model, redirectAttributes);
    }

    /**
     * Mengambil data produk terbaru berdasarkan ID dan menyiapkannya untuk halaman
     * detail produk agar tidak terjadi duplikasi logika antar-endpoint.
     *
     * @param id                 ID produk yang dicari
     * @param currentUser        pengguna yang sedang login
     * @param session            session HTTP aktif
     * @param model              model untuk mengirim objek produk ke view
     * @param redirectAttributes atribut flash jika produk tidak ditemukan
     * @return nama template {@code customer/product-detail} atau redirect ke
     *         {@code /customer/home}
     */
    private String renderProductDetail(
            Long id,
            User currentUser,
            HttpSession session,
            Model model,
            RedirectAttributes redirectAttributes) {
        try {
            Product product = productService.getProductById(id);
            model.addAttribute("product", product);
            model.addAttribute("currentUser", currentUser);
            model.addAttribute("cartCount", getCartCount(session));
            return "customer/product-detail";
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/customer/home";
        }
    }

    /**
     * Menghitung total kuantitas barang di dalam keranjang belanja session.
     *
     * @param session session HTTP aktif
     * @return jumlah total item di keranjang
     */
    @SuppressWarnings("unchecked")
    private int getCartCount(HttpSession session) {
        Map<Long, Integer> cart = (Map<Long, Integer>) session.getAttribute(TransactionController.SESSION_CART);
        if (cart == null) {
            return 0;
        }
        int totalItems = 0;
        for (Integer qty : cart.values()) {
            if (qty != null) {
                totalItems += qty;
            }
        }
        return totalItems;
    }

    /**
     * Mengambil objek pengguna yang sedang login dari session HTTP.
     *
     * @param session session HTTP aktif
     * @return objek {@link User} jika sudah login, atau {@code null} jika belum
     */
    private User getLoggedInUser(HttpSession session) {
        return (User) session.getAttribute(AuthController.SESSION_USER);
    }

    /**
     * Memeriksa apakah pengguna yang sedang login memiliki hak akses Admin.
     *
     * @param session session HTTP aktif
     * @return {@code true} jika pengguna sudah login dan memiliki role ADMIN
     */
    private boolean isAuthorizedAdmin(HttpSession session) {
        return authService.isAdmin(getLoggedInUser(session));
    }
}