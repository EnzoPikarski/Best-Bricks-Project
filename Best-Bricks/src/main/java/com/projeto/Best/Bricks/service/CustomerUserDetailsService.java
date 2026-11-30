package com.projeto.Best.Bricks.service;

import com.projeto.Best.Bricks.dao.CustomerDAO;
import com.projeto.Best.Bricks.model.Customer;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CustomerUserDetailsService implements UserDetailsService {

    private final CustomerDAO customerDAO;

    public CustomerUserDetailsService(CustomerDAO customerDAO) {
        this.customerDAO = customerDAO;
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        Customer customer = customerDAO.buscarPorEmail(email.trim())
                .orElseThrow(() -> new UsernameNotFoundException("Cliente não encontrado para o e-mail informado."));

        return User.builder()
                .username(customer.getEmail())
                .password(customer.getPasswordHash())
                .disabled(!customer.isActive())
                .authorities(List.of(new SimpleGrantedAuthority("ROLE_" + customer.getRole().name())))
                .build();
    }
}
