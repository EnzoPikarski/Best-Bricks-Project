package com.projeto.Best.Bricks.controller;

import com.projeto.Best.Bricks.config.SecurityConfig;
import com.projeto.Best.Bricks.model.Category;
import com.projeto.Best.Bricks.model.Customer;
import com.projeto.Best.Bricks.service.CartService;
import com.projeto.Best.Bricks.service.CategoryService;
import com.projeto.Best.Bricks.service.CustomerService;
import jakarta.servlet.http.HttpSession;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import java.util.List;
import java.util.UUID;

@ControllerAdvice
public class GlobalModelAttributes {

    private final CategoryService categoryService;
    private final CartService cartService;
    private final CustomerService customerService;

    public GlobalModelAttributes(CategoryService categoryService,
                                 CartService cartService,
                                 CustomerService customerService) {
        this.categoryService = categoryService;
        this.cartService = cartService;
        this.customerService = customerService;
    }

    @ModelAttribute("navCategories")
    public List<Category> navCategories() {
        return categoryService.findActiveCategories();
    }

    @ModelAttribute("cartItemCount")
    public int cartItemCount(Authentication authentication, HttpSession session) {
        Customer customer = resolveCustomer(authentication);
        String token = (String) session.getAttribute(SecurityConfig.CART_SESSION_KEY);
        return cartService.getCartItemCount(customer, token);
    }

    @ModelAttribute("loggedCustomer")
    public Customer loggedCustomer(Authentication authentication) {
        return resolveCustomer(authentication);
    }

    private Customer resolveCustomer(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()
                || authentication instanceof AnonymousAuthenticationToken) {
            return null;
        }
        return customerService.findOptionalByEmail(authentication.getName()).orElse(null);
    }

    public static String ensureSessionToken(HttpSession session) {
        Object existing = session.getAttribute(SecurityConfig.CART_SESSION_KEY);
        if (existing instanceof String token && !token.isBlank()) {
            return token;
        }
        String token = UUID.randomUUID().toString();
        session.setAttribute(SecurityConfig.CART_SESSION_KEY, token);
        return token;
    }
}
