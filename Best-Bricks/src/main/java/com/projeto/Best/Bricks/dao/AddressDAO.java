package com.projeto.Best.Bricks.dao;

import com.projeto.Best.Bricks.model.Address;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.util.List;
import java.util.Optional;

@Repository
public class AddressDAO {

    @Autowired
    DataSource dataSource;

    JdbcTemplate jdbc;

    @PostConstruct
    private void initialize() {
        jdbc = new JdbcTemplate(dataSource);
    }

    private final RowMapper<Address> rowMapper = (rs, rowNum) -> {
        Address a = new Address();
        a.setId(rs.getLong("id"));
        a.setCustomerId(rs.getLong("customer_id"));
        a.setLabel(rs.getString("label"));
        a.setRecipientName(rs.getString("recipient_name"));
        a.setZipCode(rs.getString("zip_code"));
        a.setStreet(rs.getString("street"));
        a.setNumber(rs.getString("number"));
        a.setComplement(rs.getString("complement"));
        a.setNeighborhood(rs.getString("neighborhood"));
        a.setCity(rs.getString("city"));
        a.setState(rs.getString("state"));
        a.setDefaultAddress(rs.getBoolean("default_address"));
        return a;
    };

    public Address inserir(Address address) {
        String sql = """
                INSERT INTO addresses (
                    customer_id, label, recipient_name, zip_code, street, number,
                    complement, neighborhood, city, state, default_address
                ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                RETURNING id
                """;
        Object[] campos = new Object[] {
                address.getCustomerId(),
                address.getLabel(),
                address.getRecipientName(),
                address.getZipCode(),
                address.getStreet(),
                address.getNumber(),
                address.getComplement(),
                address.getNeighborhood(),
                address.getCity(),
                address.getState(),
                address.isDefaultAddress()
        };
        Long id = jdbc.queryForObject(sql, Long.class, campos);
        address.setId(id);
        return address;
    }

    public void atualizar(Address address) {
        String sql = """
                UPDATE addresses
                SET label = ?, recipient_name = ?, zip_code = ?, street = ?, number = ?,
                    complement = ?, neighborhood = ?, city = ?, state = ?, default_address = ?
                WHERE id = ? AND customer_id = ?
                """;
        Object[] campos = new Object[] {
                address.getLabel(),
                address.getRecipientName(),
                address.getZipCode(),
                address.getStreet(),
                address.getNumber(),
                address.getComplement(),
                address.getNeighborhood(),
                address.getCity(),
                address.getState(),
                address.isDefaultAddress(),
                address.getId(),
                address.getCustomerId()
        };
        jdbc.update(sql, campos);
    }

    public void desmarcarPadraoDoCliente(Long customerId) {
        String sql = "UPDATE addresses SET default_address = FALSE WHERE customer_id = ?";
        jdbc.update(sql, customerId);
    }

    public List<Address> listarPorCliente(Long customerId) {
        String sql = """
                SELECT * FROM addresses
                WHERE customer_id = ?
                ORDER BY default_address DESC, id DESC
                """;
        return jdbc.query(sql, rowMapper, customerId);
    }

    public Optional<Address> buscarPorIdECliente(Long addressId, Long customerId) {
        String sql = "SELECT * FROM addresses WHERE id = ? AND customer_id = ?";
        List<Address> list = jdbc.query(sql, rowMapper, addressId, customerId);
        return list.isEmpty() ? Optional.empty() : Optional.of(list.get(0));
    }

    public void excluir(Long addressId, Long customerId) {
        String sql = "DELETE FROM addresses WHERE id = ? AND customer_id = ?";
        jdbc.update(sql, addressId, customerId);
    }
}
