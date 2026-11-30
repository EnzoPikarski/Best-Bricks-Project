package com.projeto.Best.Bricks.dao;

import com.projeto.Best.Bricks.model.Payment;
import com.projeto.Best.Bricks.model.PaymentMethod;
import com.projeto.Best.Bricks.model.PaymentStatus;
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
public class PaymentDAO {

    @Autowired
    DataSource dataSource;

    JdbcTemplate jdbc;

    @PostConstruct
    private void initialize() {
        jdbc = new JdbcTemplate(dataSource);
    }

    private final RowMapper<Payment> rowMapper = (rs, rowNum) -> {
        Payment p = new Payment();
        p.setId(rs.getLong("id"));
        p.setOrderId(rs.getLong("order_id"));
        p.setMethod(PaymentMethod.valueOf(rs.getString("method")));
        p.setStatus(PaymentStatus.valueOf(rs.getString("status")));
        p.setAmount(rs.getBigDecimal("amount"));
        p.setInstallments(rs.getInt("installments"));
        p.setPixCopyPasteCode(rs.getString("pix_copy_paste_code"));
        p.setCardHolderName(rs.getString("card_holder_name"));
        p.setCardBrand(rs.getString("card_brand"));
        p.setCardLast4(rs.getString("card_last4"));
        p.setSimulatedMode(rs.getBoolean("simulated_mode"));
        p.setDisclaimer(rs.getString("disclaimer"));
        Timestamp createdTs = rs.getTimestamp("created_at");
        if (createdTs != null) {
            p.setCreatedAt(createdTs.toLocalDateTime());
        }
        Timestamp paidTs = rs.getTimestamp("paid_at");
        if (paidTs != null) {
            p.setPaidAt(paidTs.toLocalDateTime());
        }
        return p;
    };

    public Payment inserir(Payment payment) {
        LocalDateTime createdAt = payment.getCreatedAt() != null ? payment.getCreatedAt() : LocalDateTime.now();
        payment.setCreatedAt(createdAt);

        String sql = """
                INSERT INTO payments (
                    order_id, method, status, amount, installments,
                    pix_copy_paste_code, card_holder_name, card_brand, card_last4,
                    simulated_mode, disclaimer, created_at, paid_at
                ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                RETURNING id
                """;
        Object[] campos = new Object[] {
                payment.getOrderId(),
                payment.getMethod().name(),
                payment.getStatus().name(),
                payment.getAmount(),
                payment.getInstallments(),
                payment.getPixCopyPasteCode(),
                payment.getCardHolderName(),
                payment.getCardBrand(),
                payment.getCardLast4(),
                payment.isSimulatedMode(),
                payment.getDisclaimer(),
                Timestamp.valueOf(createdAt),
                payment.getPaidAt() != null ? Timestamp.valueOf(payment.getPaidAt()) : null
        };
        Long id = jdbc.queryForObject(sql, Long.class, campos);
        payment.setId(id);
        return payment;
    }

    public void atualizarStatusEPagamento(Long paymentId, PaymentStatus status, LocalDateTime paidAt) {
        String sql = "UPDATE payments SET status = ?, paid_at = ? WHERE id = ?";
        jdbc.update(
                sql,
                status.name(),
                paidAt != null ? Timestamp.valueOf(paidAt) : null,
                paymentId
        );
    }

    public Optional<Payment> buscarPorPedidoId(Long orderId) {
        String sql = "SELECT * FROM payments WHERE order_id = ?";
        List<Payment> list = jdbc.query(sql, rowMapper, orderId);
        return list.isEmpty() ? Optional.empty() : Optional.of(list.get(0));
    }
}
