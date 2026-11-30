package com.projeto.Best.Bricks.controller.admin;

import com.projeto.Best.Bricks.dto.ProductForm;
import com.projeto.Best.Bricks.exception.DuplicateResourceException;
import com.projeto.Best.Bricks.exception.InvalidOperationException;
import com.projeto.Best.Bricks.model.Product;
import com.projeto.Best.Bricks.model.ProductImage;
import com.projeto.Best.Bricks.service.CategoryService;
import com.projeto.Best.Bricks.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.stream.Collectors;

@Controller
@RequestMapping("/admin/produtos")
public class AdminProductController {

    private final ProductService productService;
    private final CategoryService categoryService;

    public AdminProductController(ProductService productService, CategoryService categoryService) {
        this.productService = productService;
        this.categoryService = categoryService;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("products", productService.findAllForAdmin());
        return "admin/products";
    }

    @GetMapping("/novo")
    public String newForm(Model model) {
        model.addAttribute("productForm", new ProductForm());
        model.addAttribute("categories", categoryService.findAll());
        return "admin/product-form";
    }

    @GetMapping("/{id}/editar")
    public String editForm(@PathVariable Long id, Model model) {
        Product product = productService.findById(id);
        ProductForm form = new ProductForm();
        form.setId(product.getId());
        form.setCategoryId(product.getCategory().getId());
        form.setSku(product.getSku());
        form.setName(product.getName());
        form.setDescription(product.getDescription());
        form.setPieceCount(product.getPieceCount());
        form.setRecommendedAge(product.getRecommendedAge());
        form.setMinAge(product.getMinAge());
        form.setOfficialPrice(product.getOfficialPrice());
        form.setStockQuantity(product.getStockQuantity());
        form.setFeatured(product.isFeatured());
        form.setNewRelease(product.isNewRelease());
        form.setOnSale(product.isOnSale());
        form.setActive(product.isActive());
        form.setSourceReference(product.getSourceReference());
        form.setDataStatus(product.getDataStatus());
        form.setImageUrlsText(product.getImages().stream()
                .map(ProductImage::getImageUrl)
                .collect(Collectors.joining("\n")));

        model.addAttribute("productForm", form);
        model.addAttribute("categories", categoryService.findAll());
        return "admin/product-form";
    }

    @PostMapping("/salvar")
    public String save(@Valid @ModelAttribute("productForm") ProductForm form,
                       BindingResult bindingResult,
                       Model model,
                       RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("categories", categoryService.findAll());
            return "admin/product-form";
        }
        try {
            productService.saveProduct(form);
            redirectAttributes.addFlashAttribute("successMessage", "Produto salvo com sucesso!");
            return "redirect:/admin/produtos";
        } catch (DuplicateResourceException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            model.addAttribute("categories", categoryService.findAll());
            return "admin/product-form";
        }
    }

    @PostMapping("/{id}/estoque")
    public String updateStock(@PathVariable Long id,
                              @RequestParam int stockQuantity,
                              RedirectAttributes redirectAttributes) {
        try {
            productService.updateStock(id, stockQuantity);
            redirectAttributes.addFlashAttribute("successMessage", "Estoque atualizado.");
        } catch (InvalidOperationException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/produtos";
    }

    @PostMapping("/{id}/excluir")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        productService.deleteProduct(id);
        redirectAttributes.addFlashAttribute("successMessage", "Produto removido do catálogo.");
        return "redirect:/admin/produtos";
    }
}
