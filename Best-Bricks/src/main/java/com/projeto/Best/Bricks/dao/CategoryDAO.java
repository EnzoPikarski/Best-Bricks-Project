package com.projeto.Best.Bricks.dao;

import com.projeto.Best.Bricks.model.Category;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.util.List;
import java.util.Optional;

@Repository
public class CategoryDAO {

    @Autowired
    DataSource dataSource;

    JdbcTemplate jdbc;

    @PostConstruct
    private void initialize() {
        jdbc = new JdbcTemplate(dataSource);
    }

    private final RowMapper<Category> rowMapper = (rs, rowNum) -> {
        Category c = new Category();
        c.setId(rs.getLong("id"));
        c.setName(rs.getString("name"));
        c.setSlug(rs.getString("slug"));
        c.setDescription(rs.getString("description"));
        c.setBannerImageUrl(rs.getString("banner_image_url"));
        c.setDisplayOrder(rs.getInt("display_order"));
        c.setActive(rs.getBoolean("active"));
        return c;
    };

    public Category inserir(Category category) {
        String sql = """
                INSERT INTO categories (name, slug, description, banner_image_url, display_order, active)
                VALUES (?, ?, ?, ?, ?, ?)
                RETURNING id
                """;
        Object[] campos = new Object[] {
                category.getName(),
                category.getSlug(),
                category.getDescription(),
                category.getBannerImageUrl(),
                category.getDisplayOrder(),
                category.isActive()
        };
        Long id = jdbc.queryForObject(sql, Long.class, campos);
        category.setId(id);
        return category;
    }

    public void atualizar(Category category) {
        String sql = """
                UPDATE categories
                SET name = ?, slug = ?, description = ?, banner_image_url = ?, display_order = ?, active = ?
                WHERE id = ?
                """;
        Object[] campos = new Object[] {
                category.getName(),
                category.getSlug(),
                category.getDescription(),
                category.getBannerImageUrl(),
                category.getDisplayOrder(),
                category.isActive(),
                category.getId()
        };
        jdbc.update(sql, campos);
    }

    public void excluir(Long id) {
        String sql = "DELETE FROM categories WHERE id = ?";
        jdbc.update(sql, id);
    }

    public Optional<Category> buscarPorId(Long id) {
        String sql = "SELECT * FROM categories WHERE id = ?";
        List<Category> list = jdbc.query(sql, rowMapper, id);
        return list.isEmpty() ? Optional.empty() : Optional.of(list.get(0));
    }

    public Optional<Category> buscarPorSlug(String slug) {
        String sql = "SELECT * FROM categories WHERE slug = ?";
        List<Category> list = jdbc.query(sql, rowMapper, slug);
        return list.isEmpty() ? Optional.empty() : Optional.of(list.get(0));
    }

    public List<Category> listarAtivasOrdenadas() {
        String sql = "SELECT * FROM categories WHERE active = TRUE ORDER BY display_order ASC, name ASC";
        return jdbc.query(sql, rowMapper);
    }

    public List<Category> listarTodasOrdenadas() {
        String sql = "SELECT * FROM categories ORDER BY display_order ASC, name ASC";
        return jdbc.query(sql, rowMapper);
    }

    public boolean existePorSlug(String slug) {
        String sql = "SELECT COUNT(*) FROM categories WHERE slug = ?";
        Integer count = jdbc.queryForObject(sql, Integer.class, slug);
        return count != null && count > 0;
    }

    public boolean existePorNome(String name) {
        String sql = "SELECT COUNT(*) FROM categories WHERE LOWER(name) = LOWER(?)";
        Integer count = jdbc.queryForObject(sql, Integer.class, name);
        return count != null && count > 0;
    }
}
