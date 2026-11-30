package com.projeto.Best.Bricks.dao;

import com.projeto.Best.Bricks.model.Customer;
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
public class CustomerDAO {

    @Autowired
    DataSource dataSource;

    JdbcTemplate jdbc;

    @PostConstruct
    private void initialize() {
        jdbc = new JdbcTemplate(dataSource);
    }

    private final RowMapper<Customer> rowMapper = (rs, rowNum) -> {
        Customer c = new Customer();
        c.setId(rs.getLong("id"));
        c.setFullName(rs.getString("full_name"));
        c.setEmail(rs.getString("email"));
        c.setCpf(rs.getString("cpf"));
        c.setPhone(rs.getString("phone"));
        c.setPasswordHash(rs.getString("password_hash"));
        c.setRole(Role.valueOf(rs.getString("role")));
        c.setActive(rs.getBoolean("active"));
        Timestamp ts = rs.getTimestamp("created_at");
        if (ts != null) {
            c.setCreatedAt(ts.toLocalDateTime());
        }
        return c;
    };

    public Customer inserir(Customer customer) {
        LocalDateTime createdAt = customer.getCreatedAt() != null ? customer.getCreatedAt() : LocalDateTime.now();
        customer.setCreatedAt(createdAt);

        String sql = """
                INSERT INTO customers (full_name, email, cpf, phone, password_hash, role, active, created_at)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                RETURNING id
                """;
        Object[] campos = new Object[] {
                customer.getFullName(),
                customer.getEmail() != null ? customer.getEmail().trim().toLowerCase() : null,
                customer.getCpf(),
                customer.getPhone(),
                customer.getPasswordHash(),
                customer.getRole().name(),
                customer.isActive(),
                Timestamp.valueOf(createdAt)
        };
        Long id = jdbc.queryForObject(sql, Long.class, campos);
        customer.setId(id);
        return customer;
    }

    public void atualizar(Customer customer) {
        String sql = """
                UPDATE customers
                SET full_name = ?, phone = ?, active = ?
                WHERE id = ?
                """;
        Object[] campos = new Object[] {
                customer.getFullName(),
                customer.getPhone(),
                customer.isActive(),
                customer.getId()
        };
        jdbc.update(sql, campos);
    }

    public Optional<Customer> buscarPorId(Long id) {
        String sql = "SELECT * FROM customers WHERE id = ?";
        List<Customer> list = jdbc.query(sql, rowMapper, id);
        return list.isEmpty() ? Optional.empty() : Optional.of(list.get(0));
    }

    public Optional<Customer> buscarPorEmail(String email) {
        String sql = "SELECT * FROM customers WHERE LOWER(email) = LOWER(?)";
        List<Customer> list = jdbc.query(sql, rowMapper, email);
        return list.isEmpty() ? Optional.empty() : Optional.of(list.get(0));
    }

    public boolean existePorEmail(String email) {
        String sql = "SELECT COUNT(*) FROM customers WHERE LOWER(email) = LOWER(?)";
        Integer count = jdbc.queryForObject(sql, Integer.class, email);
        return count != null && count > 0;
    }

    public boolean existePorCpf(String cpf) {
        String sql = "SELECT COUNT(*) FROM customers WHERE cpf = ?";
        Integer count = jdbc.queryForObject(sql, Integer.class, cpf);
        return count != null && count > 0;
    }

    public List<Customer> listarTodos() {
        String sql = "SELECT * FROM customers ORDER BY id ASC";
        return jdbc.query(sql, rowMapper);
    }

    public void excluir(Long id) {
        String sql = "DELETE FROM customers WHERE id = ?";
        jdbc.update(sql, id);
    }
}
