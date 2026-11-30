package com.projeto.Best.Bricks.dao;

import com.projeto.Best.Bricks.model.Customer;
import com.projeto.Best.Bricks.model.CustomerOrder;
import com.projeto.Best.Bricks.model.OrderItem;
import com.projeto.Best.Bricks.model.OrderStatus;
import com.projeto.Best.Bricks.model.Payment;
import com.projeto.Best.Bricks.model.Role;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public class OrderDAO {

    private static final String BASE_SELECT = """
            SELECT o.*,
                   c.id AS cust_id,
                   c.full_name AS cust_full_name,
                   c.email AS cust_email,
                   c.cpf AS cust_cpf,
                   c.phone AS cust_phone,
                   c.role AS cust_role,
                   c.active AS cust_active
            FROM customer_orders o
            INNER JOIN customers c ON c.id = o.customer_id
            """;

    @Autowired
    DataSource dataSource;

    @Autowired
    PaymentDAO paymentDAO;

    JdbcTemplate jdbc;

    @PostConstruct
    private void initialize() {
        jdbc = new JdbcTemplate(dataSource);
    }

    private final RowMapper<CustomerOrder> orderRowMapper = (rs, rowNum) -> {
        Customer customer = new Customer();
        customer.setId(rs.getLong("cust_id"));
        customer.setFullName(rs.getString("cust_full_name"));
        customer.setEmail(rs.getString("cust_email"));
        customer.setCpf(rs.getString("cust_cpf"));
        customer.setPhone(rs.getString("cust_phone"));
        customer.setRole(Role.valueOf(rs.getString("cust_role")));
        customer.setActive(rs.getBoolean("cust_active"));

        CustomerOrder o = new CustomerOrder();
        o.setId(rs.getLong("id"));
        o.setOrderNumber(rs.getString("order_number"));
        o.setCustomer(customer);
        o.setShippingRecipientName(rs.getString("shipping_recipient_name"));
        o.setShippingZipCode(rs.getString("shipping_zip_code"));
        o.setShippingStreet(rs.getString("shipping_street"));
        o.setShippingNumber(rs.getString("shipping_number"));
        o.setShippingComplement(rs.getString("shipping_complement"));
        o.setShippingNeighborhood(rs.getString("shipping_neighborhood"));
        o.setShippingCity(rs.getString("shipping_city"));
        o.setShippingState(rs.getString("shipping_state"));
        o.setOfficialSubtotal(rs.getBigDecimal("official_subtotal"));
        o.setDiscountTotal(rs.getBigDecimal("discount_total"));
        o.setTotalAmount(rs.getBigDecimal("total_amount"));
        o.setStatus(OrderStatus.valueOf(rs.getString("status")));
        Timestamp ts = rs.getTimestamp("created_at");
        if (ts != null) {
            o.setCreatedAt(ts.toLocalDateTime());
        }
        return o;
    };

    private final RowMapper<OrderItem> itemRowMapper = (rs, rowNum) -> {
        OrderItem item = new OrderItem();
        item.setId(rs.getLong("id"));
        item.setOrderId(rs.getLong("order_id"));
        item.setProductId(rs.getObject("product_id", Long.class));
        item.setProductNameSnapshot(rs.getString("product_name_snapshot"));
        item.setSkuSnapshot(rs.getString("sku_snapshot"));
        item.setImageUrlSnapshot(rs.getString("image_url_snapshot"));
        item.setOfficialUnitPriceSnapshot(rs.getBigDecimal("official_unit_price_snapshot"));
        item.setUnitPriceSnapshot(rs.getBigDecimal("unit_price_snapshot"));
        item.setQuantity(rs.getInt("quantity"));
        item.setLineTotal(rs.getBigDecimal("line_total"));
        return item;
    };

    public CustomerOrder inserirPedidoCompleto(CustomerOrder order) {
        LocalDateTime createdAt = order.getCreatedAt() != null ? order.getCreatedAt() : LocalDateTime.now();
        order.setCreatedAt(createdAt);

        String sqlOrder = """
                INSERT INTO customer_orders (
                    order_number, customer_id, shipping_recipient_name, shipping_zip_code,
                    shipping_street, shipping_number, shipping_complement, shipping_neighborhood,
                    shipping_city, shipping_state, official_subtotal, discount_total,
                    total_amount, status, created_at
                ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                RETURNING id
                """;
        Object[] campos = new Object[] {
                order.getOrderNumber(),
                order.getCustomerId(),
                order.getShippingRecipientName(),
                order.getShippingZipCode(),
                order.getShippingStreet(),
                order.getShippingNumber(),
                order.getShippingComplement(),
                order.getShippingNeighborhood(),
                order.getShippingCity(),
                order.getShippingState(),
                order.getOfficialSubtotal(),
                order.getDiscountTotal(),
                order.getTotalAmount(),
                order.getStatus().name(),
                Timestamp.valueOf(createdAt)
        };
        Long orderId = jdbc.queryForObject(sqlOrder, Long.class, campos);
        order.setId(orderId);

        String sqlItem = """
                INSERT INTO order_items (
                    order_id, product_id, product_name_snapshot, sku_snapshot,
                    image_url_snapshot, official_unit_price_snapshot,
                    unit_price_snapshot, quantity, line_total
                ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
                RETURNING id
                """;
        for (OrderItem item : order.getItems()) {
            item.setOrder(order);
            Long itemId = jdbc.queryForObject(
                    sqlItem,
                    Long.class,
                    orderId,
                    item.getProductId(),
                    item.getProductNameSnapshot(),
                    item.getSkuSnapshot(),
                    item.getImageUrlSnapshot(),
                    item.getOfficialUnitPriceSnapshot(),
                    item.getUnitPriceSnapshot(),
                    item.getQuantity(),
                    item.getLineTotal()
            );
            item.setId(itemId);
        }

        if (order.getPayment() != null) {
            order.getPayment().setOrder(order);
            paymentDAO.inserir(order.getPayment());
        }

        return order;
    }

    public void atualizarStatus(Long orderId, OrderStatus status) {
        String sql = "UPDATE customer_orders SET status = ? WHERE id = ?";
        jdbc.update(sql, status.name(), orderId);
    }

    public void desvincularProdutoDosItens(Long productId) {
        String sql = "UPDATE order_items SET product_id = NULL WHERE product_id = ?";
        jdbc.update(sql, productId);
    }

    public List<CustomerOrder> listarPorCliente(Long customerId) {
        String sql = BASE_SELECT + " WHERE o.customer_id = ? ORDER BY o.created_at DESC, o.id DESC";
        List<CustomerOrder> orders = jdbc.query(sql, orderRowMapper, customerId);
        for (CustomerOrder order : orders) {
            carregarDetalhes(order);
        }
        return orders;
    }

    public Optional<CustomerOrder> buscarPorNumeroECliente(String orderNumber, Long customerId) {
        String sql = BASE_SELECT + " WHERE o.order_number = ? AND o.customer_id = ?";
        List<CustomerOrder> list = jdbc.query(sql, orderRowMapper, orderNumber, customerId);
        if (list.isEmpty()) {
            return Optional.empty();
        }
        CustomerOrder order = list.get(0);
        carregarDetalhes(order);
        return Optional.of(order);
    }

    public Optional<CustomerOrder> buscarPorId(Long id) {
        String sql = BASE_SELECT + " WHERE o.id = ?";
        List<CustomerOrder> list = jdbc.query(sql, orderRowMapper, id);
        if (list.isEmpty()) {
            return Optional.empty();
        }
        CustomerOrder order = list.get(0);
        carregarDetalhes(order);
        return Optional.of(order);
    }

    public List<CustomerOrder> listarTodosMaisRecentes() {
        String sql = BASE_SELECT + " ORDER BY o.created_at DESC, o.id DESC";
        List<CustomerOrder> orders = jdbc.query(sql, orderRowMapper);
        for (CustomerOrder order : orders) {
            carregarDetalhes(order);
        }
        return orders;
    }

    private void carregarDetalhes(CustomerOrder order) {
        String sqlItems = "SELECT * FROM order_items WHERE order_id = ? ORDER BY id ASC";
        List<OrderItem> items = jdbc.query(sqlItems, itemRowMapper, order.getId());
        for (OrderItem item : items) {
            item.setOrder(order);
        }
        order.setItems(items);

        Optional<Payment> paymentOpt = paymentDAO.buscarPorPedidoId(order.getId());
        if (paymentOpt.isPresent()) {
            Payment payment = paymentOpt.get();
            payment.setOrder(order);
            order.setPayment(payment);
        }
    }
}
