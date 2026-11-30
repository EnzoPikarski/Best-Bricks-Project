package com.projeto.Best.Bricks.dao;

import com.projeto.Best.Bricks.model.Cart;
import com.projeto.Best.Bricks.model.CartItem;
import com.projeto.Best.Bricks.model.Category;
import com.projeto.Best.Bricks.model.Product;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.sql.Date;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class CartDAO {

    @Autowired
    DataSource dataSource;

    @Autowired
    ProductDAO productDAO;

    JdbcTemplate jdbc;

    @PostConstruct
    private void initialize() {
        jdbc = new JdbcTemplate(dataSource);
    }

    private final RowMapper<Cart> cartRowMapper = (rs, rowNum) -> {
        Cart c = new Cart();
        c.setId(rs.getLong("id"));
        c.setCustomerId(rs.getObject("customer_id", Long.class));
        c.setSessionToken(rs.getString("session_token"));
        Timestamp ts = rs.getTimestamp("updated_at");
        if (ts != null) {
            c.setUpdatedAt(ts.toLocalDateTime());
        }
        return c;
    };

    private final RowMapper<CartItem> cartItemRowMapper = (rs, rowNum) -> {
        Category cat = new Category();
        cat.setId(rs.getLong("cat_id"));
        cat.setName(rs.getString("cat_name"));
        cat.setSlug(rs.getString("cat_slug"));

        Product p = new Product();
        p.setId(rs.getLong("p_id"));
        p.setCategory(cat);
        p.setSku(rs.getString("p_sku"));
        p.setName(rs.getString("p_name"));
        p.setSlug(rs.getString("p_slug"));
        p.setDescription(rs.getString("p_description"));
        p.setPieceCount(rs.getInt("p_piece_count"));
        p.setRecommendedAge(rs.getString("p_recommended_age"));
        p.setMinAge(rs.getInt("p_min_age"));
        p.setOfficialPrice(rs.getBigDecimal("p_official_price"));
        p.setBestBricksPrice(rs.getBigDecimal("p_best_bricks_price"));
        p.setStockQuantity(rs.getInt("p_stock_quantity"));
        p.setFeatured(rs.getBoolean("p_featured"));
        p.setNewRelease(rs.getBoolean("p_new_release"));
        p.setOnSale(rs.getBoolean("p_on_sale"));
        p.setSourceReference(rs.getString("p_source_reference"));
        Date checked = rs.getDate("p_source_checked_at");
        if (checked != null) {
            p.setSourceCheckedAt(checked.toLocalDate());
        }
        p.setDataStatus(rs.getString("p_data_status"));
        p.setActive(rs.getBoolean("p_active"));

        CartItem item = new CartItem();
        item.setId(rs.getLong("ci_id"));
        item.setCartId(rs.getLong("ci_cart_id"));
        item.setProduct(p);
        item.setQuantity(rs.getInt("ci_quantity"));
        return item;
    };

    public Cart inserirCarrinho(Cart cart) {
        LocalDateTime now = LocalDateTime.now();
        cart.setUpdatedAt(now);
        String sql = """
                INSERT INTO carts (customer_id, session_token, updated_at)
                VALUES (?, ?, ?)
                RETURNING id
                """;
        Long id = jdbc.queryForObject(sql, Long.class, cart.getCustomerId(), cart.getSessionToken(), Timestamp.valueOf(now));
        cart.setId(id);
        return cart;
    }

    public Optional<Cart> buscarPorClienteId(Long customerId) {
        String sql = "SELECT * FROM carts WHERE customer_id = ?";
        List<Cart> list = jdbc.query(sql, cartRowMapper, customerId);
        if (list.isEmpty()) {
            return Optional.empty();
        }
        Cart cart = list.get(0);
        carregarItens(cart);
        return Optional.of(cart);
    }

    public Optional<Cart> buscarPorSessionToken(String sessionToken) {
        String sql = "SELECT * FROM carts WHERE session_token = ?";
        List<Cart> list = jdbc.query(sql, cartRowMapper, sessionToken);
        if (list.isEmpty()) {
            return Optional.empty();
        }
        Cart cart = list.get(0);
        carregarItens(cart);
        return Optional.of(cart);
    }

    public void inserirItem(Long cartId, Long productId, int quantity) {
        String sql = "INSERT INTO cart_items (cart_id, product_id, quantity) VALUES (?, ?, ?)";
        jdbc.update(sql, cartId, productId, quantity);
        atualizarDataCarrinho(cartId);
    }

    public void atualizarQuantidadeItem(Long cartId, Long productId, int quantity) {
        String sql = "UPDATE cart_items SET quantity = ? WHERE cart_id = ? AND product_id = ?";
        jdbc.update(sql, quantity, cartId, productId);
        atualizarDataCarrinho(cartId);
    }

    public void removerItem(Long cartId, Long productId) {
        String sql = "DELETE FROM cart_items WHERE cart_id = ? AND product_id = ?";
        jdbc.update(sql, cartId, productId);
        atualizarDataCarrinho(cartId);
    }

    public void removerItensPorProduto(Long productId) {
        String sql = "DELETE FROM cart_items WHERE product_id = ?";
        jdbc.update(sql, productId);
    }

    public void limparItens(Long cartId) {
        String sql = "DELETE FROM cart_items WHERE cart_id = ?";
        jdbc.update(sql, cartId);
        atualizarDataCarrinho(cartId);
    }

    public void excluirCarrinho(Long cartId) {
        String sql = "DELETE FROM carts WHERE id = ?";
        jdbc.update(sql, cartId);
    }

    public int somarQuantidadeItensPorCliente(Long customerId) {
        String sql = """
                SELECT COALESCE(SUM(ci.quantity), 0)
                FROM cart_items ci
                INNER JOIN carts c ON c.id = ci.cart_id
                WHERE c.customer_id = ?
                """;
        Integer sum = jdbc.queryForObject(sql, Integer.class, customerId);
        return sum != null ? sum : 0;
    }

    public int somarQuantidadeItensPorSessao(String sessionToken) {
        String sql = """
                SELECT COALESCE(SUM(ci.quantity), 0)
                FROM cart_items ci
                INNER JOIN carts c ON c.id = ci.cart_id
                WHERE c.session_token = ?
                """;
        Integer sum = jdbc.queryForObject(sql, Integer.class, sessionToken);
        return sum != null ? sum : 0;
    }

    private void atualizarDataCarrinho(Long cartId) {
        String sql = "UPDATE carts SET updated_at = ? WHERE id = ?";
        jdbc.update(sql, Timestamp.valueOf(LocalDateTime.now()), cartId);
    }

    private void carregarItens(Cart cart) {
        String sql = """
                SELECT ci.id AS ci_id,
                       ci.cart_id AS ci_cart_id,
                       ci.quantity AS ci_quantity,
                       p.id AS p_id,
                       p.sku AS p_sku,
                       p.name AS p_name,
                       p.slug AS p_slug,
                       p.description AS p_description,
                       p.piece_count AS p_piece_count,
                       p.recommended_age AS p_recommended_age,
                       p.min_age AS p_min_age,
                       p.official_price AS p_official_price,
                       p.best_bricks_price AS p_best_bricks_price,
                       p.stock_quantity AS p_stock_quantity,
                       p.featured AS p_featured,
                       p.new_release AS p_new_release,
                       p.on_sale AS p_on_sale,
                       p.source_reference AS p_source_reference,
                       p.source_checked_at AS p_source_checked_at,
                       p.data_status AS p_data_status,
                       p.active AS p_active,
                       c.id AS cat_id,
                       c.name AS cat_name,
                       c.slug AS cat_slug
                FROM cart_items ci
                INNER JOIN products p ON p.id = ci.product_id
                INNER JOIN categories c ON c.id = p.category_id
                WHERE ci.cart_id = ?
                ORDER BY ci.id ASC
                """;
        List<CartItem> items = jdbc.query(sql, cartItemRowMapper, cart.getId());
        List<Product> products = new ArrayList<>();
        for (CartItem item : items) {
            item.setCart(cart);
            products.add(item.getProduct());
        }
        productDAO.carregarImagens(products);
        cart.setItems(items);
    }
}
