package com.projeto.Best.Bricks.controller.admin;

import com.projeto.Best.Bricks.dto.CategoryForm;
import com.projeto.Best.Bricks.exception.DuplicateResourceException;
import com.projeto.Best.Bricks.exception.InvalidOperationException;
import com.projeto.Best.Bricks.model.Category;
import com.projeto.Best.Bricks.service.CategoryService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/categorias")
public class AdminCategoryController {

    private final CategoryService categoryService;

    public AdminCategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("categories", categoryService.findAll());
        if (!model.containsAttribute("categoryForm")) {
            model.addAttribute("categoryForm", new CategoryForm());
        }
        return "admin/categories";
    }

    @GetMapping("/{id}/editar")
    public String edit(@PathVariable Long id, Model model) {
        Category cat = categoryService.findById(id);
        CategoryForm form = new CategoryForm();
        form.setId(cat.getId());
        form.setName(cat.getName());
        form.setSlug(cat.getSlug());
        form.setDescription(cat.getDescription());
        form.setBannerImageUrl(cat.getBannerImageUrl());
        form.setDisplayOrder(cat.getDisplayOrder());
        form.setActive(cat.isActive());

        model.addAttribute("categories", categoryService.findAll());
        model.addAttribute("categoryForm", form);
        return "admin/categories";
    }

    @PostMapping("/salvar")
    public String save(@Valid @ModelAttribute("categoryForm") CategoryForm form,
                       BindingResult bindingResult,
                       Model model,
                       RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("categories", categoryService.findAll());
            return "admin/categories";
        }
        try {
            categoryService.save(form);
            redirectAttributes.addFlashAttribute("successMessage", "Linha LEGO salva com sucesso.");
            return "redirect:/admin/categorias";
        } catch (DuplicateResourceException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            model.addAttribute("categories", categoryService.findAll());
            return "admin/categories";
        }
    }

    @PostMapping("/{id}/excluir")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            categoryService.delete(id);
            redirectAttributes.addFlashAttribute("successMessage", "Linha removida com sucesso.");
        } catch (InvalidOperationException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/categorias";
    }
}
