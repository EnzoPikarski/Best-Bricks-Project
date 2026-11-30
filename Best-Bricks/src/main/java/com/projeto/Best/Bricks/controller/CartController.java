package com.projeto.Best.Bricks.controller;

import com.projeto.Best.Bricks.exception.InsufficientStockException;
import com.projeto.Best.Bricks.exception.InvalidOperationException;
import com.projeto.Best.Bricks.model.Cart;
import com.projeto.Best.Bricks.model.Customer;
import com.projeto.Best.Bricks.service.CartService;
import com.projeto.Best.Bricks.service.CustomerService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/carrinho")
public class CartController {

    private final CartService cartService;
    private final CustomerService customerService;

    public CartController(CartService cartService, CustomerService customerService) {
        this.cartService = cartService;
        this.customerService = customerService;
    }

    @GetMapping
    public String viewCart(Authentication authentication, HttpSession session, Model model) {
        Customer customer = resolveCustomer(authentication);
        String token = GlobalModelAttributes.ensureSessionToken(session);
        Cart cart = cartService.getOrCreateCart(customer, token);
        model.addAttribute("cart", cart);
        return "cart/index";
    }

    @PostMapping("/adicionar")
    public String addItem(@RequestParam Long productId,
                          @RequestParam(defaultValue = "1") int quantity,
                          Authentication authentication,
                          HttpSession session,
                          HttpServletRequest request,
                          RedirectAttributes redirectAttributes) {
        Customer customer = resolveCustomer(authentication);
        String token = GlobalModelAttributes.ensureSessionToken(session);
        try {
            cartService.addItem(customer, token, productId, quantity);
            redirectAttributes.addFlashAttribute("successMessage", "Conjunto adicionado ao carrinho!");
        } catch (InsufficientStockException | InvalidOperationException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
            String referer = request.getHeader("Referer");
            if (referer != null && !referer.isBlank()) {
                return "redirect:" + referer;
            }
        }
        return "redirect:/carrinho";
    }

    @PostMapping("/atualizar")
    public String updateQuantity(@RequestParam Long productId,
                                 @RequestParam int quantity,
                                 Authentication authentication,
                                 HttpSession session,
                                 RedirectAttributes redirectAttributes) {
        Customer customer = resolveCustomer(authentication);
        String token = GlobalModelAttributes.ensureSessionToken(session);
        try {
            cartService.updateQuantity(customer, token, productId, quantity);
            redirectAttributes.addFlashAttribute("successMessage", "Quantidade atualizada.");
        } catch (InsufficientStockException | InvalidOperationException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/carrinho";
    }

    @PostMapping("/remover")
    public String removeItem(@RequestParam Long productId,
                             Authentication authentication,
                             HttpSession session,
                             RedirectAttributes redirectAttributes) {
        Customer customer = resolveCustomer(authentication);
        String token = GlobalModelAttributes.ensureSessionToken(session);
        cartService.removeItem(customer, token, productId);
        redirectAttributes.addFlashAttribute("successMessage", "Item removido do carrinho.");
        return "redirect:/carrinho";
    }

    private Customer resolveCustomer(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()
                || authentication instanceof AnonymousAuthenticationToken) {
            return null;
        }
        return customerService.findByEmail(authentication.getName());
    }
}
