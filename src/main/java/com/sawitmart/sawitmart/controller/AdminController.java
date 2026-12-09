package com.sawitmart.sawitmart.controller;

import com.sawitmart.sawitmart.service.AdminService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    @GetMapping("/admin/dashboard")
    public String dashboard(Model model) {

        model.addAttribute(
            "totalProducts",
            adminService.getTotalProducts()
        );

        model.addAttribute(
            "totalTransactions",
            adminService.getTotalTransactions()
        );

        model.addAttribute(
            "pendingTransactions",
            adminService.getPendingTransactions()
        );

        model.addAttribute(
            "completedTransactions",
            adminService.getCompletedTransactions()
        );
        return "admin/dashboard";
    }

    // Menampilkan daftar transaksi admin
    @GetMapping("/admin/transactions")
    public String transactions(Model model) {

        model.addAttribute(
            "transactions",
            adminService.getAllTransactions()
        );

        return "admin/transactions";
    }

    // Menampilkan detail transaksi
    @GetMapping("/admin/transactions/{id}")
    public String transactionDetail(
            @PathVariable Long id,
            Model model) {

        model.addAttribute(
            "details",
            adminService.getTransactionDetails(id)
        );

        return "admin/transaction-detail";
    }


    // Memproses konfirmasi pesanan
    @PostMapping("/admin/transactions/{id}/confirm")
    public String confirmTransaction(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes) {

        try {
            adminService.confirmTransaction(id);

            redirectAttributes.addFlashAttribute(
                "successMessage",
                "Pesanan berhasil dikonfirmasi dan stok telah diperbarui."
            );

        } catch (IllegalStateException e) {

            redirectAttributes.addFlashAttribute(
                "errorMessage",
                e.getMessage()
            );
        }

        return "redirect:/admin/transactions";
    }

}
