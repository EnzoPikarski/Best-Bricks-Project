package com.projeto.Best.Bricks.controller;

import com.projeto.Best.Bricks.service.CategoryService;
import com.projeto.Best.Bricks.service.ProductService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    private final CategoryService categoryService;
    private final ProductService productService;

    public HomeController(CategoryService categoryService, ProductService productService) {
        this.categoryService = categoryService;
        this.productService = productService;
    }

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("categories", categoryService.findActiveCategories());
        model.addAttribute("featuredProducts", productService.findFeatured());
        model.addAttribute("newReleases", productService.findNewReleases());
        model.addAttribute("offerProducts", productService.findOffers());
        return "home/index";
    }

    @GetMapping("/acesso-negado")
    public String accessDenied() {
        return "error/access-denied";
    }
}
