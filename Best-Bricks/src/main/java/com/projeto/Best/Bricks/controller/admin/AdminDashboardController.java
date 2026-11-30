package com.projeto.Best.Bricks.controller.admin;

import com.projeto.Best.Bricks.model.CustomerOrder;
import com.projeto.Best.Bricks.model.OrderStatus;
import com.projeto.Best.Bricks.model.Product;
import com.projeto.Best.Bricks.service.CategoryService;
import com.projeto.Best.Bricks.service.ContactService;
import com.projeto.Best.Bricks.service.CustomerService;
import com.projeto.Best.Bricks.service.OrderService;
import com.projeto.Best.Bricks.service.ProductService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.util.List;

@Controller
@RequestMapping("/admin")
public class AdminDashboardController {

    private final ProductService productService;
    private final CategoryService categoryService;
    private final OrderService orderService;
    private final CustomerService customerService;
    private final ContactService contactService;

    public AdminDashboardController(ProductService productService,
                                    CategoryService categoryService,
                                    OrderService orderService,
                                    CustomerService customerService,
                                    ContactService contactService) {
        this.productService = productService;
        this.categoryService = categoryService;
        this.orderService = orderService;
        this.customerService = customerService;
        this.contactService = contactService;
    }

    @GetMapping
    public String dashboard(Model model) {
        List<Product> products = productService.findAllForAdmin();
        List<CustomerOrder> orders = orderService.findAllOrders();

        BigDecimal totalRevenue = orders.stream()
                .filter(o -> o.getStatus() != OrderStatus.CANCELLED)
                .map(CustomerOrder::getTotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        long lowStockCount = products.stream()
                .filter(p -> p.getStockQuantity() <= 5)
                .count();

        model.addAttribute("totalProducts", products.size());
        model.addAttribute("totalCategories", categoryService.findAll().size());
        model.addAttribute("totalOrders", orders.size());
        model.addAttribute("totalCustomers", customerService.findAll().size());
        model.addAttribute("lowStockCount", lowStockCount);
        model.addAttribute("totalRevenue", totalRevenue);
        model.addAttribute("recentOrders", orders.stream().limit(8).toList());
        model.addAttribute("lowStockProducts", products.stream().filter(p -> p.getStockQuantity() <= 5).limit(8).toList());
        return "admin/dashboard";
    }

    @GetMapping("/clientes")
    public String customers(Model model) {
        model.addAttribute("customers", customerService.findAll());
        return "admin/customers";
    }

    @GetMapping("/mensagens")
    public String messages(Model model) {
        model.addAttribute("messages", contactService.findAll());
        return "admin/messages";
    }

    @PostMapping("/mensagens/{id}/alternar")
    public String toggleMessageResolved(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        contactService.toggleResolved(id);
        redirectAttributes.addFlashAttribute("successMessage", "Status da mensagem atualizado.");
        return "redirect:/admin/mensagens";
    }
}
