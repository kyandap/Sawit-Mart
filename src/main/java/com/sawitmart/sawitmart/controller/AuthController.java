package com.sawitmart.sawitmart.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.sawitmart.sawitmart.entity.User;
import com.sawitmart.sawitmart.exception.InvalidLoginException;
import com.sawitmart.sawitmart.service.AuthService;

import jakarta.servlet.http.HttpSession;

/**
 * Controller yang menangani proses autentikasi pengguna (login dan logout)
 * serta pengalihan halaman berdasarkan hak akses (ADMIN atau CUSTOMER).
 */
@Controller
public class AuthController {

    public static final String SESSION_USER = "loggedInUser";
    public static final String SESSION_ROLE = "userRole";
    public static final String SESSION_NAME = "userName";

    private final AuthService authService;

    /**
     * Konstruktor dengan dependency injection untuk {@link AuthService}.
     *
     * @param authService service autentikasi
     */
    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    /**
     * Mengarahkan halaman utama ke halaman login atau halaman sesuai role jika
     * sudah login.
     *
     * @param session session HTTP pengguna saat ini
     * @return string redirect tujuan
     */
    @GetMapping("/")
    public String index(HttpSession session) {
        User loggedInUser = (User) session.getAttribute(SESSION_USER);
        if (loggedInUser != null) {
            return redirectByRole(loggedInUser);
        }
        return "redirect:/login";
    }

    /**
     * Menampilkan halaman login. Jika pengguna sudah login, langsung diarahkan
     * sesuai role.
     *
     * @param session session HTTP pengguna saat ini
     * @return nama template {@code login} atau redirect
     */
    @GetMapping("/login")
    public String showLoginPage(HttpSession session) {
        User loggedInUser = (User) session.getAttribute(SESSION_USER);
        if (loggedInUser != null) {
            return redirectByRole(loggedInUser);
        }
        return "login";
    }

    /**
     * Memproses permintaan login dari form autentikasi.
     *
     * @param username           username yang dimasukkan pengguna
     * @param password           password mentah yang dimasukkan pengguna
     * @param session            session HTTP untuk menyimpan data pengguna yang
     *                           login
     * @param model              model untuk mengirim pesan error ke tampilan login
     * @param redirectAttributes atribut flash untuk pesan selamat datang
     * @return redirect ke dashboard admin / beranda customer, atau kembali ke
     *         halaman login jika gagal
     */
    @PostMapping("/login")
    public String processLogin(
            @RequestParam("username") String username,
            @RequestParam("password") String password,
            HttpSession session,
            Model model,
            RedirectAttributes redirectAttributes) {
        try {
            User user = authService.authenticate(username, password);
            session.setAttribute(SESSION_USER, user);
            session.setAttribute(SESSION_ROLE, user.getRole());
            session.setAttribute(SESSION_NAME, user.getName());

            redirectAttributes.addFlashAttribute("successMessage", "Selamat datang, " + user.getName() + "!");
            return redirectByRole(user);
        } catch (InvalidLoginException e) {
            model.addAttribute("errorMessage", e.getMessage());
            model.addAttribute("username", username);
            return "login";
        }
    }

    /**
     * Memproses logout pengguna dan menghapus seluruh data session aktif.
     *
     * @param session            session HTTP pengguna
     * @param redirectAttributes atribut flash untuk pesan status logout
     * @return redirect ke halaman login
     */
    @GetMapping("/logout")
    public String logout(HttpSession session, RedirectAttributes redirectAttributes) {
        User loggedInUser = (User) session.getAttribute(SESSION_USER);
        if (loggedInUser != null) {
            String message = loggedInUser.logout();
            redirectAttributes.addFlashAttribute("successMessage", message);
        }
        session.invalidate();
        return "redirect:/login";
    }

    /**
     * Menentukan URL tujuan setelah login berdasarkan role pengguna.
     *
     * @param user pengguna yang terautentikasi
     * @return string redirect sesuai role
     */
    private String redirectByRole(User user) {
        if (authService.isAdmin(user)) {
            return "redirect:/admin/dashboard";
        }
        return "redirect:/customer/home";
    }
}