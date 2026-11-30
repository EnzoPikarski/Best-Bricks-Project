package com.projeto.Best.Bricks.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Customer {

    private Long id;
    private String fullName;
    private String email;
    private String cpf;
    private String phone;
    private String passwordHash;
    private Role role = Role.CUSTOMER;
    private boolean active = true;
    private LocalDateTime createdAt;
    private List<Address> addresses = new ArrayList<>();
    private List<CustomerOrder> orders = new ArrayList<>();

    public Customer() {
    }

    public Customer(String fullName, String email, String cpf, String phone) {
        this.fullName = fullName;
        setEmail(email);
        this.cpf = cpf;
        this.phone = phone;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email != null ? email.trim().toLowerCase() : null; }

    public String getCpf() { return cpf; }
    public void setCpf(String cpf) { this.cpf = cpf; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }

    public Role getRole() { return role; }
    public void setRole(Role role) { this.role = role; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public List<Address> getAddresses() { return addresses; }
    public void setAddresses(List<Address> addresses) { this.addresses = addresses; }

    public List<CustomerOrder> getOrders() { return orders; }
    public void setOrders(List<CustomerOrder> orders) { this.orders = orders; }
}
