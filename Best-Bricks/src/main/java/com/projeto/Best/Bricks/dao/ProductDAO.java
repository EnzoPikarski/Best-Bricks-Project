package com.projeto.Best.Bricks.dao;

import com.projeto.Best.Bricks.dto.CatalogFilter;
import com.projeto.Best.Bricks.model.Category;
import com.projeto.Best.Bricks.model.Product;
import com.projeto.Best.Bricks.model.ProductImage;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.sql.Date;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public class ProductDAO {

    private static final String BASE_SELECT = """
            SELECT p.*,
                   c.id AS cat_id,
                   c.name AS cat_name,
                   c.slug AS cat_slug,
                   c.description AS cat_description,
                   c.banner_image_url AS cat_banner_image_url,
                   c.display_order AS cat_display_order,
                   c.active AS cat_active
            FROM products p
            INNER JOIN categories c ON c.id = p.category_id
            """;

    @Autowired
    DataSource dataSource;

    JdbcTemplate jdbc;

    @PostConstruct
    private void initialize() {
        jdbc = new JdbcTemplate(dataSource);
    }

    private final RowMapper<Product> productRowMapper = (rs, rowNum) -> {
        Category cat = new Category();
        cat.setId(rs.getLong("cat_id"));
        cat.setName(rs.getString("cat_name"));
        cat.setSlug(rs.getString("cat_slug"));
        cat.setDescription(rs.getString("cat_description"));
        cat.setBannerImageUrl(rs.getString("cat_banner_image_url"));
        cat.setDisplayOrder(rs.getInt("cat_display_order"));
        cat.setActive(rs.getBoolean("cat_active"));

        Product p = new Product();
        p.setId(rs.getLong("id"));
        p.setCategory(cat);
        p.setSku(rs.getString("sku"));
        p.setName(rs.getString("name"));
        p.setSlug(rs.getString("slug"));
        p.setDescription(rs.getString("description"));
        p.setPieceCount(rs.getInt("piece_count"));
        p.setRecommendedAge(rs.getString("recommended_age"));
        p.setMinAge(rs.getInt("min_age"));
        p.setOfficialPrice(rs.getBigDecimal("official_price"));
        p.setBestBricksPrice(rs.getBigDecimal("best_bricks_price"));
        p.setStockQuantity(rs.getInt("stock_quantity"));
        p.setFeatured(rs.getBoolean("featured"));
        p.setNewRelease(rs.getBoolean("new_release"));
        p.setOnSale(rs.getBoolean("on_sale"));
        p.setSourceReference(rs.getString("source_reference"));
        Date checked = rs.getDate("source_checked_at");
        if (checked != null) {
            p.setSourceCheckedAt(checked.toLocalDate());
        }
        p.setDataStatus(rs.getString("data_status"));
        p.setActive(rs.getBoolean("active"));
        return p;
    };

    private final RowMapper<ProductImage> imageRowMapper = (rs, rowNum) -> {
        ProductImage img = new ProductImage();
        img.setId(rs.getLong("id"));
        img.setProductId(rs.getLong("product_id"));
        img.setImageUrl(rs.getString("image_url"));
        img.setAltText(rs.getString("alt_text"));
        img.setSortOrder(rs.getInt("sort_order"));
        return img;
    };

    public Product inserir(Product product) {
        product.recalculatePrices();
        String sql = """
                INSERT INTO products (
                    category_id, sku, name, slug, description, piece_count,
                    recommended_age, min_age, official_price, best_bricks_price,
                    stock_quantity, featured, new_release, on_sale,
                    source_reference, source_checked_at, data_status, active
                ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                RETURNING id
                """;
        Object[] campos = new Object[] {
                product.getCategoryId(),
                product.getSku(),
                product.getName(),
                product.getSlug(),
                product.getDescription(),
                product.getPieceCount(),
                product.getRecommendedAge(),
                product.getMinAge(),
                product.getOfficialPrice(),
                product.getBestBricksPrice(),
                product.getStockQuantity(),
                product.isFeatured(),
                product.isNewRelease(),
                product.isOnSale(),
                product.getSourceReference(),
                product.getSourceCheckedAt() != null ? Date.valueOf(product.getSourceCheckedAt()) : null,
                product.getDataStatus(),
                product.isActive()
        };
        Long id = jdbc.queryForObject(sql, Long.class, campos);
        product.setId(id);

        salvarImagens(product);
        return product;
    }

    public Product atualizar(Product product) {
        product.recalculatePrices();
        String sql = """
                UPDATE products
                SET category_id = ?, sku = ?, name = ?, slug = ?, description = ?,
                    piece_count = ?, recommended_age = ?, min_age = ?,
                    official_price = ?, best_bricks_price = ?, stock_quantity = ?,
                    featured = ?, new_release = ?, on_sale = ?,
                    source_reference = ?, source_checked_at = ?, data_status = ?, active = ?
                WHERE id = ?
                """;
        Object[] campos = new Object[] {
                product.getCategoryId(),
                product.getSku(),
                product.getName(),
                product.getSlug(),
                product.getDescription(),
                product.getPieceCount(),
                product.getRecommendedAge(),
                product.getMinAge(),
                product.getOfficialPrice(),
                product.getBestBricksPrice(),
                product.getStockQuantity(),
                product.isFeatured(),
                product.isNewRelease(),
                product.isOnSale(),
                product.getSourceReference(),
                product.getSourceCheckedAt() != null ? Date.valueOf(product.getSourceCheckedAt()) : null,
                product.getDataStatus(),
                product.isActive(),
                product.getId()
        };
        jdbc.update(sql, campos);

        jdbc.update("DELETE FROM product_images WHERE product_id = ?", product.getId());
        salvarImagens(product);
        return product;
    }

    public void atualizarEstoque(Long productId, int stockQuantity) {
        String sql = "UPDATE products SET stock_quantity = ? WHERE id = ?";
        jdbc.update(sql, stockQuantity, productId);
    }

    public void excluir(Long productId) {
        String sql = "DELETE FROM products WHERE id = ?";
        jdbc.update(sql, productId);
    }

    public Optional<Product> buscarPorId(Long id) {
        String sql = BASE_SELECT + " WHERE p.id = ?";
        List<Product> list = jdbc.query(sql, productRowMapper, id);
        if (list.isEmpty()) {
            return Optional.empty();
        }
        Product product = list.get(0);
        carregarImagens(List.of(product));
        return Optional.of(product);
    }

    public Optional<Product> buscarAtivoPorSlug(String slug) {
        String sql = BASE_SELECT + " WHERE p.slug = ? AND p.active = TRUE";
        List<Product> list = jdbc.query(sql, productRowMapper, slug);
        if (list.isEmpty()) {
            return Optional.empty();
        }
        Product product = list.get(0);
        carregarImagens(List.of(product));
        return Optional.of(product);
    }

    public Optional<Product> buscarPorSku(String sku) {
        String sql = BASE_SELECT + " WHERE p.sku = ?";
        List<Product> list = jdbc.query(sql, productRowMapper, sku);
        if (list.isEmpty()) {
            return Optional.empty();
        }
        Product product = list.get(0);
        carregarImagens(List.of(product));
        return Optional.of(product);
    }

    public boolean existePorSku(String sku) {
        String sql = "SELECT COUNT(*) FROM products WHERE sku = ?";
        Integer count = jdbc.queryForObject(sql, Integer.class, sku);
        return count != null && count > 0;
    }

    public long contarPorCategoria(Long categoryId) {
        String sql = "SELECT COUNT(*) FROM products WHERE category_id = ?";
        Long count = jdbc.queryForObject(sql, Long.class, categoryId);
        return count != null ? count : 0L;
    }

    public List<Product> listarTodosOrdenadosPorIdDesc() {
        String sql = BASE_SELECT + " ORDER BY p.id DESC";
        List<Product> list = jdbc.query(sql, productRowMapper);
        carregarImagens(list);
        return list;
    }

    public List<Product> listarDestaques(int limite) {
        String sql = BASE_SELECT + " WHERE p.active = TRUE AND p.featured = TRUE ORDER BY p.id DESC LIMIT ?";
        List<Product> list = jdbc.query(sql, productRowMapper, limite);
        carregarImagens(list);
        return list;
    }

    public List<Product> listarLancamentos(int limite) {
        String sql = BASE_SELECT + " WHERE p.active = TRUE AND p.new_release = TRUE ORDER BY p.id DESC LIMIT ?";
        List<Product> list = jdbc.query(sql, productRowMapper, limite);
        carregarImagens(list);
        return list;
    }

    public List<Product> listarOfertas(int limite) {
        String sql = BASE_SELECT + " WHERE p.active = TRUE AND p.on_sale = TRUE ORDER BY p.best_bricks_price ASC LIMIT ?";
        List<Product> list = jdbc.query(sql, productRowMapper, limite);
        carregarImagens(list);
        return list;
    }

    public List<Product> listarAtivosPorCategoria(Long categoryId, int limite) {
        String sql = BASE_SELECT + " WHERE p.category_id = ? AND p.active = TRUE ORDER BY p.id ASC LIMIT ?";
        List<Product> list = jdbc.query(sql, productRowMapper, categoryId, limite);
        carregarImagens(list);
        return list;
    }

    public List<Product> buscarCatalogoComFiltros(CatalogFilter filter) {
        StringBuilder sql = new StringBuilder(BASE_SELECT);
        sql.append(" WHERE p.active = TRUE AND c.active = TRUE");
        List<Object> params = new ArrayList<>();

        if (filter.getQ() != null && !filter.getQ().isBlank()) {
            String pattern = "%" + filter.getQ().trim().toLowerCase() + "%";
            sql.append(" AND (LOWER(p.name) LIKE ? OR LOWER(p.sku) LIKE ? OR LOWER(p.description) LIKE ? OR LOWER(c.name) LIKE ?)");
            params.add(pattern);
            params.add(pattern);
            params.add(pattern);
            params.add(pattern);
        }

        if (filter.getCategory() != null && !filter.getCategory().isBlank()) {
            sql.append(" AND c.slug = ?");
            params.add(filter.getCategory().trim());
        }

        if (filter.getMinPrice() != null) {
            sql.append(" AND p.best_bricks_price >= ?");
            params.add(filter.getMinPrice());
        }

        if (filter.getMaxPrice() != null) {
            sql.append(" AND p.best_bricks_price <= ?");
            params.add(filter.getMaxPrice());
        }

        if (filter.isAvailableOnly()) {
            sql.append(" AND p.stock_quantity > 0");
        }

        if (filter.getAgeRange() != null && !filter.getAgeRange().isBlank()) {
            switch (filter.getAgeRange()) {
                case "0-5" -> {
                    sql.append(" AND p.min_age <= ?");
                    params.add(5);
                }
                case "6-8" -> {
                    sql.append(" AND p.min_age BETWEEN ? AND ?");
                    params.add(6);
                    params.add(8);
                }
                case "9-12" -> {
                    sql.append(" AND p.min_age BETWEEN ? AND ?");
                    params.add(9);
                    params.add(12);
                }
                case "13-17" -> {
                    sql.append(" AND p.min_age BETWEEN ? AND ?");
                    params.add(13);
                    params.add(17);
                }
                case "18+" -> {
                    sql.append(" AND p.min_age >= ?");
                    params.add(18);
                }
                default -> { }
            }
        }

        String sort = filter.getSort() != null ? filter.getSort() : "relevance";
        String orderBy = switch (sort) {
            case "price_asc" -> " ORDER BY p.best_bricks_price ASC";
            case "price_desc" -> " ORDER BY p.best_bricks_price DESC";
            case "pieces_desc" -> " ORDER BY p.piece_count DESC";
            case "newest" -> " ORDER BY p.new_release DESC, p.id DESC";
            default -> " ORDER BY p.featured DESC, c.display_order ASC, p.id ASC";
        };
        sql.append(orderBy);

        List<Product> results = jdbc.query(sql.toString(), productRowMapper, params.toArray());
        carregarImagens(results);
        return results;
    }

    private void salvarImagens(Product product) {
        if (product.getImages() == null || product.getImages().isEmpty()) {
            return;
        }
        String sqlImg = """
                INSERT INTO product_images (product_id, image_url, alt_text, sort_order)
                VALUES (?, ?, ?, ?)
                RETURNING id
                """;
        for (ProductImage img : product.getImages()) {
            Long imgId = jdbc.queryForObject(
                    sqlImg,
                    Long.class,
                    product.getId(),
                    img.getImageUrl(),
                    img.getAltText(),
                    img.getSortOrder()
            );
            img.setId(imgId);
            img.setProduct(product);
        }
    }

    public void carregarImagens(List<Product> products) {
        if (products == null || products.isEmpty()) {
            return;
        }
        Map<Long, Product> byId = new HashMap<>();
        List<Object> ids = new ArrayList<>();
        for (Product p : products) {
            p.setImages(new ArrayList<>());
            byId.put(p.getId(), p);
            ids.add(p.getId());
        }

        String placeholders = String.join(",", Collections.nCopies(ids.size(), "?"));
        String sql = "SELECT * FROM product_images WHERE product_id IN (" + placeholders + ") ORDER BY product_id ASC, sort_order ASC, id ASC";
        List<ProductImage> images = jdbc.query(sql, imageRowMapper, ids.toArray());
        for (ProductImage img : images) {
            Product owner = byId.get(img.getProductId());
            if (owner != null) {
                img.setProduct(owner);
                owner.getImages().add(img);
            }
        }
    }
}
