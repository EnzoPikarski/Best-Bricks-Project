package com.projeto.Best.Bricks.service;

import com.projeto.Best.Bricks.dao.CategoryDAO;
import com.projeto.Best.Bricks.dao.ProductDAO;
import com.projeto.Best.Bricks.dto.CategoryForm;
import com.projeto.Best.Bricks.exception.DuplicateResourceException;
import com.projeto.Best.Bricks.exception.InvalidOperationException;
import com.projeto.Best.Bricks.exception.ResourceNotFoundException;
import com.projeto.Best.Bricks.model.Category;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CategoryService {

    private final CategoryDAO categoryDAO;
    private final ProductDAO productDAO;

    public CategoryService(CategoryDAO categoryDAO, ProductDAO productDAO) {
        this.categoryDAO = categoryDAO;
        this.productDAO = productDAO;
    }

    @Transactional(readOnly = true)
    public List<Category> findActiveCategories() {
        return categoryDAO.listarAtivasOrdenadas();
    }

    @Transactional(readOnly = true)
    public List<Category> findAll() {
        return categoryDAO.listarTodasOrdenadas();
    }

    @Transactional(readOnly = true)
    public Category findById(Long id) {
        return categoryDAO.buscarPorId(id)
                .orElseThrow(() -> new ResourceNotFoundException("Linha LEGO não encontrada."));
    }

    @Transactional(readOnly = true)
    public Category findBySlug(String slug) {
        return categoryDAO.buscarPorSlug(slug)
                .orElseThrow(() -> new ResourceNotFoundException("Linha LEGO não encontrada."));
    }

    @Transactional
    public Category save(CategoryForm form) {
        String desiredSlug = (form.getSlug() != null && !form.getSlug().isBlank())
                ? SlugUtils.toSlug(form.getSlug())
                : SlugUtils.toSlug(form.getName());

        Category category;
        boolean isUpdate = form.getId() != null;
        if (isUpdate) {
            category = findById(form.getId());
            if (!category.getSlug().equals(desiredSlug) && categoryDAO.existePorSlug(desiredSlug)) {
                throw new DuplicateResourceException("Já existe outra linha com este slug.");
            }
        } else {
            if (categoryDAO.existePorNome(form.getName().trim())) {
                throw new DuplicateResourceException("Já existe uma linha LEGO com este nome.");
            }
            if (categoryDAO.existePorSlug(desiredSlug)) {
                throw new DuplicateResourceException("Já existe uma linha LEGO com este identificador.");
            }
            category = new Category();
        }

        category.setName(form.getName().trim());
        category.setSlug(desiredSlug);
        category.setDescription(form.getDescription() != null ? form.getDescription().trim() : null);
        category.setBannerImageUrl(form.getBannerImageUrl() != null ? form.getBannerImageUrl().trim() : null);
        category.setDisplayOrder(form.getDisplayOrder());
        category.setActive(form.isActive());

        if (isUpdate) {
            categoryDAO.atualizar(category);
            return category;
        }
        return categoryDAO.inserir(category);
    }

    @Transactional
    public void delete(Long id) {
        Category category = findById(id);
        long productsCount = productDAO.contarPorCategoria(category.getId());
        if (productsCount > 0) {
            throw new InvalidOperationException(
                    "Não é possível excluir esta linha porque existem " + productsCount + " produto(s) vinculados.");
        }
        categoryDAO.excluir(category.getId());
    }
}
