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

import com.sawitmart.sawitmart.controller.AuthController;
import com.sawitmart.sawitmart.entity.Product;
import com.sawitmart.sawitmart.entity.Transaction;
import com.sawitmart.sawitmart.entity.User;
import com.sawitmart.sawitmart.service.ProductService;
import com.sawitmart.sawitmart.service.TransactionService;

import jakarta.servlet.http.HttpSession;

@Controller
public class TransactionController {

    private static final String SESSION_CART = "shoppingCart";

    private final TransactionService transactionService;
    private final ProductService productService;

    public TransactionController(
            TransactionService transactionService,
            ProductService productService) {
        this.transactionService = transactionService;
        this.productService = productService;
    }

    @SuppressWarnings("unchecked")
    private Map<Long, Integer> getCart(HttpSession session) {
        Map<Long, Integer> cart =
                (Map<Long, Integer>) session.getAttribute(SESSION_CART);

        if (cart == null) {
            cart = new LinkedHashMap<>();
            session.setAttribute(SESSION_CART, cart);
        }

        return cart;
    }

    private User getLoggedInUser(HttpSession session) {
        return (User) session.getAttribute(AuthController.SESSION_USER);
    }

    @GetMapping("/customer/cart")
    public String showCart(HttpSession session, Model model) {
        if (getLoggedInUser(session) == null) {
            return "redirect:/login";
        }

        Map<Long, Integer> cart = getCart(session);
        Map<Product, Integer> cartItems = new LinkedHashMap<>();
        double total = 0;

        for (Map.Entry<Long, Integer> item : cart.entrySet()) {
            try {
                Product product = productService.getProductById(item.getKey());
                cartItems.put(product, item.getValue());
                total += product.getPrice() * item.getValue();
            } catch (IllegalArgumentException e) {
                // Produk yang sudah tidak tersedia dilewati.
            }
        }

        model.addAttribute("cartItems", cartItems);
        model.addAttribute("total", total);
        return "customer/cart";
    }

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
                throw new IllegalArgumentException(
                        "Jumlah melebihi stok produk yang tersedia.");
            }

            cart.put(id, newQuantity);
            session.setAttribute(SESSION_CART, cart);
            redirectAttributes.addFlashAttribute(
                    "successMessage", "Produk berhasil ditambahkan ke keranjang.");

        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }

        return "redirect:/customer/cart";
    }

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
            redirectAttributes.addFlashAttribute(
                    "errorMessage", "Produk tidak ditemukan di keranjang.");
            return "redirect:/customer/cart";
        }

        if (quantity <= 0) {
            cart.remove(id);
            redirectAttributes.addFlashAttribute(
                    "successMessage", "Produk dihapus dari keranjang.");
        } else {
            try {
                Product product = productService.getProductById(id);

                if (quantity > product.getStock()) {
                    throw new IllegalArgumentException(
                            "Jumlah melebihi stok produk yang tersedia.");
                }

                cart.put(id, quantity);
                redirectAttributes.addFlashAttribute(
                        "successMessage", "Jumlah produk berhasil diperbarui.");

            } catch (IllegalArgumentException e) {
                redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            }
        }

        session.setAttribute(SESSION_CART, cart);
        return "redirect:/customer/cart";
    }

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

        redirectAttributes.addFlashAttribute(
                "successMessage", "Produk berhasil dihapus dari keranjang.");

        return "redirect:/customer/cart";
    }

    @GetMapping("/customer/checkout")
    public String showCheckout(HttpSession session, Model model) {
        if (getLoggedInUser(session) == null) {
            return "redirect:/login";
        }

        Map<Long, Integer> cart = getCart(session);

        if (cart.isEmpty()) {
            return "redirect:/customer/cart";
        }

        model.addAttribute("cart", cart);
        return "customer/checkout";
    }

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
            Transaction transaction =
                    transactionService.checkout(user, cart, paymentMethod);

            cart.clear();
            session.setAttribute(SESSION_CART, cart);

            redirectAttributes.addFlashAttribute(
                    "successMessage", "Checkout berhasil. Nomor invoice: "
                            + transaction.getInvoiceNumber());

            return "redirect:/customer/transactions";

        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/customer/cart";
        }
    }

    @GetMapping("/customer/transactions")
    public String showTransactionHistory(
            HttpSession session,
            Model model) {

        User user = getLoggedInUser(session);

        if (user == null) {
            return "redirect:/login";
        }

        List<Transaction> transactions =
                transactionService.getTransactionHistory(user);

        model.addAttribute("transactions", transactions);
        return "customer/transactions";
    }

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
            Transaction transaction =
                    transactionService.getTransactionById(id);

            if (!transaction.getUser().getId().equals(user.getId())) {
                redirectAttributes.addFlashAttribute(
                        "errorMessage", "Kamu tidak memiliki akses ke transaksi ini.");
                return "redirect:/customer/transactions";
            }

            model.addAttribute("transaction", transaction);
            return "customer/transaction-detail";

        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/customer/transactions";
        }
    }
}
