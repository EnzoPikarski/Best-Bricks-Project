package com.projeto.Best.Bricks.service;

import com.projeto.Best.Bricks.dao.CartDAO;
import com.projeto.Best.Bricks.dao.OrderDAO;
import com.projeto.Best.Bricks.dao.ProductDAO;
import com.projeto.Best.Bricks.dto.CatalogFilter;
import com.projeto.Best.Bricks.dto.ProductForm;
import com.projeto.Best.Bricks.exception.DuplicateResourceException;
import com.projeto.Best.Bricks.exception.InvalidOperationException;
import com.projeto.Best.Bricks.exception.ResourceNotFoundException;
import com.projeto.Best.Bricks.model.Category;
import com.projeto.Best.Bricks.model.Product;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

@Service
public class ProductService {

    private final ProductDAO productDAO;
    private final CategoryService categoryService;
    private final CartDAO cartDAO;
    private final OrderDAO orderDAO;

    public ProductService(ProductDAO productDAO,
                          CategoryService categoryService,
                          CartDAO cartDAO,
                          OrderDAO orderDAO) {
        this.productDAO = productDAO;
        this.categoryService = categoryService;
        this.cartDAO = cartDAO;
        this.orderDAO = orderDAO;
    }

    @Transactional(readOnly = true)
    public List<Product> searchCatalog(CatalogFilter filter) {
        return productDAO.buscarCatalogoComFiltros(filter);
    }

    @Transactional(readOnly = true)
    public Product findActiveBySlug(String slug) {
        return productDAO.buscarAtivoPorSlug(slug)
                .orElseThrow(() -> new ResourceNotFoundException("Produto não encontrado."));
    }

    @Transactional(readOnly = true)
    public Product findById(Long id) {
        return productDAO.buscarPorId(id)
                .orElseThrow(() -> new ResourceNotFoundException("Produto não encontrado."));
    }

    @Transactional(readOnly = true)
    public List<Product> findFeatured() {
        return productDAO.listarDestaques(8);
    }

    @Transactional(readOnly = true)
    public List<Product> findNewReleases() {
        return productDAO.listarLancamentos(8);
    }

    @Transactional(readOnly = true)
    public List<Product> findOffers() {
        return productDAO.listarOfertas(8);
    }

    @Transactional(readOnly = true)
    public List<Product> findTop6ByCategory(Category category) {
        return productDAO.listarAtivosPorCategoria(category.getId(), 6);
    }

    @Transactional(readOnly = true)
    public List<Product> findAllForAdmin() {
        return productDAO.listarTodosOrdenadosPorIdDesc();
    }

    @Transactional
    public Product saveProduct(ProductForm form) {
        Category category = categoryService.findById(form.getCategoryId());
        String cleanSku = form.getSku().trim().toUpperCase();
        String desiredSlug = SlugUtils.toSlug(form.getName() + "-" + cleanSku);

        Product product;
        boolean isUpdate = form.getId() != null;
        if (isUpdate) {
            product = findById(form.getId());
            if (!product.getSku().equalsIgnoreCase(cleanSku) && productDAO.existePorSku(cleanSku)) {
                throw new DuplicateResourceException("Já existe outro produto com o SKU " + cleanSku + ".");
            }
        } else {
            if (productDAO.existePorSku(cleanSku)) {
                throw new DuplicateResourceException("Já existe um produto cadastrado com o SKU " + cleanSku + ".");
            }
            product = new Product();
        }

        product.setCategory(category);
        product.setSku(cleanSku);
        product.setName(form.getName().trim());
        product.setSlug(desiredSlug);
        product.setDescription(form.getDescription().trim());
        product.setPieceCount(form.getPieceCount());
        product.setRecommendedAge(form.getRecommendedAge().trim());
        product.setMinAge(form.getMinAge());
        product.setOfficialPrice(form.getOfficialPrice());
        product.setStockQuantity(form.getStockQuantity());
        product.setFeatured(form.isFeatured());
        product.setNewRelease(form.isNewRelease());
        product.setOnSale(form.isOnSale());
        product.setActive(form.isActive());
        product.setSourceReference(form.getSourceReference() != null ? form.getSourceReference().trim() : null);
        product.setSourceCheckedAt(LocalDate.now());
        product.setDataStatus(form.getDataStatus() != null ? form.getDataStatus().trim() : "VERIFIED");

        product.getImages().clear();
        if (form.getImageUrlsText() != null && !form.getImageUrlsText().isBlank()) {
            List<String> urls = Arrays.stream(form.getImageUrlsText().split("\\R"))
                    .map(String::trim)
                    .filter(s -> !s.isBlank())
                    .toList();
            for (int i = 0; i < urls.size(); i++) {
                product.addImage(urls.get(i), product.getName() + " - imagem " + (i + 1), i);
            }
        }

        if (isUpdate) {
            return productDAO.atualizar(product);
        }
        return productDAO.inserir(product);
    }

    @Transactional
    public void updateStock(Long productId, int stockQuantity) {
        if (stockQuantity < 0) {
            throw new InvalidOperationException("O estoque não pode ser negativo.");
        }
        findById(productId);
        productDAO.atualizarEstoque(productId, stockQuantity);
    }

    @Transactional
    public void deleteProduct(Long productId) {
        Product product = findById(productId);
        cartDAO.removerItensPorProduto(product.getId());
        orderDAO.desvincularProdutoDosItens(product.getId());
        productDAO.excluir(product.getId());
    }
}
