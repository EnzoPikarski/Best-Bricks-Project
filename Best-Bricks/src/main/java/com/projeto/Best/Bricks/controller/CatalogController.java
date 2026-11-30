package com.projeto.Best.Bricks.controller;

import com.projeto.Best.Bricks.dto.CatalogFilter;
import com.projeto.Best.Bricks.model.Category;
import com.projeto.Best.Bricks.model.Product;
import com.projeto.Best.Bricks.service.CategoryService;
import com.projeto.Best.Bricks.service.ProductService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Controller
public class CatalogController {

    private final ProductService productService;
    private final CategoryService categoryService;

    public CatalogController(ProductService productService, CategoryService categoryService) {
        this.productService = productService;
        this.categoryService = categoryService;
    }

    @GetMapping("/catalogo")
    public String catalog(@ModelAttribute("filter") CatalogFilter filter, Model model) {
        List<Product> products = productService.searchCatalog(filter);
        model.addAttribute("products", products);
        model.addAttribute("categories", categoryService.findActiveCategories());
        return "catalog/list";
    }

    @GetMapping("/linhas")
    public String linesOverview(Model model) {
        List<Category> categories = categoryService.findActiveCategories();
        Map<Category, List<Product>> productsByCategory = new LinkedHashMap<>();
        for (Category category : categories) {
            List<Product> items = productService.findTop6ByCategory(category);
            if (!items.isEmpty()) {
                productsByCategory.put(category, items);
            }
        }
        model.addAttribute("productsByCategory", productsByCategory);
        return "catalog/lines";
    }

    @GetMapping("/linhas/{slug}")
    public String lineDetail(@PathVariable String slug, Model model) {
        Category category = categoryService.findBySlug(slug);
        CatalogFilter filter = new CatalogFilter();
        filter.setCategory(slug);
        List<Product> products = productService.searchCatalog(filter);

        model.addAttribute("selectedCategory", category);
        model.addAttribute("filter", filter);
        model.addAttribute("products", products);
        model.addAttribute("categories", categoryService.findActiveCategories());
        return "catalog/list";
    }

    @GetMapping("/produto/{slug}")
    public String productDetail(@PathVariable String slug, Model model) {
        Product product = productService.findActiveBySlug(slug);
        List<Product> relatedProducts = productService.findTop6ByCategory(product.getCategory()).stream()
                .filter(p -> !p.getId().equals(product.getId()))
                .limit(3)
                .toList();

        model.addAttribute("product", product);
        model.addAttribute("relatedProducts", relatedProducts);
        return "catalog/detail";
    }
}
