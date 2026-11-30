package com.projeto.Best.Bricks.dao;

import com.projeto.Best.Bricks.model.ContactMessage;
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
public class ContactMessageDAO {

    @Autowired
    DataSource dataSource;

    JdbcTemplate jdbc;

    @PostConstruct
    private void initialize() {
        jdbc = new JdbcTemplate(dataSource);
    }

    private final RowMapper<ContactMessage> rowMapper = (rs, rowNum) -> {
        ContactMessage m = new ContactMessage();
        m.setId(rs.getLong("id"));
        m.setName(rs.getString("name"));
        m.setEmail(rs.getString("email"));
        m.setPhone(rs.getString("phone"));
        m.setSubject(rs.getString("subject"));
        m.setMessage(rs.getString("message"));
        m.setResolved(rs.getBoolean("resolved"));
        Timestamp ts = rs.getTimestamp("created_at");
        if (ts != null) {
            m.setCreatedAt(ts.toLocalDateTime());
        }
        return m;
    };

    public ContactMessage inserir(ContactMessage msg) {
        LocalDateTime createdAt = msg.getCreatedAt() != null ? msg.getCreatedAt() : LocalDateTime.now();
        msg.setCreatedAt(createdAt);

        String sql = """
                INSERT INTO contact_messages (name, email, phone, subject, message, resolved, created_at)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                RETURNING id
                """;
        Object[] campos = new Object[] {
                msg.getName(),
                msg.getEmail(),
                msg.getPhone(),
                msg.getSubject(),
                msg.getMessage(),
                msg.isResolved(),
                Timestamp.valueOf(createdAt)
        };
        Long id = jdbc.queryForObject(sql, Long.class, campos);
        msg.setId(id);
        return msg;
    }

    public List<ContactMessage> listarTodasMaisRecentes() {
        String sql = "SELECT * FROM contact_messages ORDER BY created_at DESC, id DESC";
        return jdbc.query(sql, rowMapper);
    }

    public Optional<ContactMessage> buscarPorId(Long id) {
        String sql = "SELECT * FROM contact_messages WHERE id = ?";
        List<ContactMessage> list = jdbc.query(sql, rowMapper, id);
        return list.isEmpty() ? Optional.empty() : Optional.of(list.get(0));
    }

    public void atualizarResolvida(Long id, boolean resolved) {
        String sql = "UPDATE contact_messages SET resolved = ? WHERE id = ?";
        jdbc.update(sql, resolved, id);
    }
}
