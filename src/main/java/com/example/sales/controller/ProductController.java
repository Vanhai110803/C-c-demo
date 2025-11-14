package com.example.sales.controller;

import com.example.sales.dao.FileProductRepository;
import com.example.sales.dao.JdbcProductRepository;
import com.example.sales.model.Product;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.support.SessionStatus;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

@Controller
@RequestMapping("/products")
@SessionAttributes("products")
public class ProductController {

    private final FileProductRepository fileRepo;
    private final JdbcProductRepository jdbcRepo = new JdbcProductRepository();

    public ProductController() {
        try {
            // đổi thư mục lưu file cho phù hợp máy của bạn
            this.fileRepo = new FileProductRepository("D:/data-sales");
        } catch (IOException e) {
            throw new RuntimeException("Không tạo được thư mục dữ liệu", e);
        }
    }

    @ModelAttribute("products")
    public List<Product> products() {
        return new ArrayList<>();
    }

    @GetMapping
    public String showPage(@ModelAttribute("products") List<Product> products,
                           Model model) {
        model.addAttribute("product", new Product());
        model.addAttribute("products", products);
        return "products";
    }

    @PostMapping("/add")
    public String addProduct(@ModelAttribute("product") Product form,
                             @ModelAttribute("products") List<Product> products,
                             Model model) {

        String error = validate(form);
        if (error != null) {
            model.addAttribute("error", error);
        } else {
            // 1) Thêm vào list trong bộ nhớ (session)
            products.add(form);

            // 2) Lưu toàn bộ list ra file TXT
            try {
                fileRepo.saveAsText(products);
            } catch (Exception e) {
                model.addAttribute("error",
                        "Đã thêm sản phẩm nhưng lỗi lưu file TXT: " + e.getMessage());
            }

            // 3) Lưu toàn bộ list vào CSDL, rồi load lại danh sách từ CSDL
            try {
                jdbcRepo.saveAll(products);          // ghi xuống DB
                List<Product> fromDb = jdbcRepo.findAll(); // đọc lại từ DB

                products.clear();
                products.addAll(fromDb);

                model.addAttribute("success",
                        "Đã thêm sản phẩm, lưu file TXT và CSDL, danh sách đang hiển thị từ CSDL.");
            } catch (SQLException e) {
                model.addAttribute("error",
                        "Đã thêm sản phẩm nhưng lỗi CSDL: " + e.getMessage());
            }
        }

        // luôn tạo lại object trống cho form
        model.addAttribute("product", new Product());
        model.addAttribute("products", products);
        return "products";
    }

    private String validate(Product p) {
        if (p.getId() <= 0) return "ID phải > 0";
        if (p.getName() == null || p.getName().trim().isEmpty())
            return "Tên sản phẩm không được rỗng";
        if (p.getPrice() < 0) return "Giá phải >= 0";
        if (p.getQuantity() < 0) return "Số lượng phải >= 0";
        return null;
    }

    @GetMapping("/reset")
    public String reset(SessionStatus status) {
        status.setComplete();
        return "redirect:/products";
    }
}
