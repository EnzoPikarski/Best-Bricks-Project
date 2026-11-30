package com.projeto.Best.Bricks.service;

import com.projeto.Best.Bricks.dao.AddressDAO;
import com.projeto.Best.Bricks.dao.CustomerDAO;
import com.projeto.Best.Bricks.dto.AddressForm;
import com.projeto.Best.Bricks.dto.ProfileUpdateForm;
import com.projeto.Best.Bricks.dto.RegisterRequest;
import com.projeto.Best.Bricks.exception.DuplicateResourceException;
import com.projeto.Best.Bricks.exception.InvalidOperationException;
import com.projeto.Best.Bricks.exception.ResourceNotFoundException;
import com.projeto.Best.Bricks.model.Address;
import com.projeto.Best.Bricks.model.Customer;
import com.projeto.Best.Bricks.model.Role;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class CustomerService {

    private final CustomerDAO customerDAO;
    private final AddressDAO addressDAO;
    private final PasswordEncoder passwordEncoder;

    public CustomerService(CustomerDAO customerDAO,
                           AddressDAO addressDAO,
                           PasswordEncoder passwordEncoder) {
        this.customerDAO = customerDAO;
        this.addressDAO = addressDAO;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public Customer register(RegisterRequest request) {
        if (!request.getPassword().equals(request.getConfirmPassword())) {
            throw new InvalidOperationException("A senha e a confirmação de senha não conferem.");
        }

        String normalizedEmail = request.getEmail().trim().toLowerCase();
        if (customerDAO.existePorEmail(normalizedEmail)) {
            throw new DuplicateResourceException("Já existe uma conta cadastrada com este e-mail.");
        }

        String normalizedCpf = SlugUtils.normalizeCpf(request.getCpf());
        if (customerDAO.existePorCpf(normalizedCpf)) {
            throw new DuplicateResourceException("Já existe uma conta cadastrada com este CPF.");
        }

        Customer customer = new Customer();
        customer.setFullName(request.getFullName().trim());
        customer.setEmail(normalizedEmail);
        customer.setCpf(normalizedCpf);
        customer.setPhone(request.getPhone().trim());
        customer.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        customer.setRole(Role.CUSTOMER);
        customer.setActive(true);
        customerDAO.inserir(customer);

        Address address = new Address();
        address.setCustomer(customer);
        address.setLabel("Principal");
        address.setRecipientName(request.getFullName().trim());
        address.setZipCode(request.getZipCode().trim());
        address.setStreet(request.getStreet().trim());
        address.setNumber(request.getNumber().trim());
        address.setComplement(request.getComplement() != null ? request.getComplement().trim() : null);
        address.setNeighborhood(request.getNeighborhood().trim());
        address.setCity(request.getCity().trim());
        address.setState(request.getState().trim().toUpperCase());
        address.setDefaultAddress(true);
        addressDAO.inserir(address);
        customer.getAddresses().add(address);

        return customer;
    }

    @Transactional
    public Customer createAdminIfAbsent(String name, String email, String rawPassword) {
        String normalizedEmail = email.trim().toLowerCase();
        Optional<Customer> existing = customerDAO.buscarPorEmail(normalizedEmail);
        if (existing.isPresent()) {
            return existing.get();
        }

        Customer admin = new Customer();
        admin.setFullName(name.trim());
        admin.setEmail(normalizedEmail);
        admin.setCpf("000.000.000-00");
        admin.setPhone("(11) 90000-0000");
        admin.setPasswordHash(passwordEncoder.encode(rawPassword));
        admin.setRole(Role.ADMIN);
        admin.setActive(true);
        return customerDAO.inserir(admin);
    }

    @Transactional(readOnly = true)
    public Customer findByEmail(String email) {
        return customerDAO.buscarPorEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Cliente não encontrado."));
    }

    @Transactional(readOnly = true)
    public Optional<Customer> findOptionalByEmail(String email) {
        if (email == null || email.isBlank()) {
            return Optional.empty();
        }
        return customerDAO.buscarPorEmail(email.trim());
    }

    @Transactional(readOnly = true)
    public List<Customer> findAll() {
        return customerDAO.listarTodos();
    }

    @Transactional
    public Customer updateProfile(Customer customer, ProfileUpdateForm form) {
        customer.setFullName(form.getFullName().trim());
        customer.setPhone(form.getPhone().trim());
        customerDAO.atualizar(customer);
        return customer;
    }

    @Transactional(readOnly = true)
    public List<Address> findAddresses(Customer customer) {
        List<Address> addresses = addressDAO.listarPorCliente(customer.getId());
        addresses.forEach(a -> a.setCustomer(customer));
        return addresses;
    }

    @Transactional
    public Address saveAddress(Customer customer, AddressForm form) {
        List<Address> existing = addressDAO.listarPorCliente(customer.getId());
        Address address;
        boolean isUpdate = form.getId() != null;
        if (isUpdate) {
            address = addressDAO.buscarPorIdECliente(form.getId(), customer.getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Endereço não encontrado."));
            address.setCustomer(customer);
        } else {
            address = new Address();
            address.setCustomer(customer);
        }

        boolean shouldBeDefault = form.isDefaultAddress() || existing.isEmpty();
        if (shouldBeDefault) {
            addressDAO.desmarcarPadraoDoCliente(customer.getId());
        }

        address.setLabel(form.getLabel().trim());
        address.setRecipientName(form.getRecipientName().trim());
        address.setZipCode(form.getZipCode().trim());
        address.setStreet(form.getStreet().trim());
        address.setNumber(form.getNumber().trim());
        address.setComplement(form.getComplement() != null ? form.getComplement().trim() : null);
        address.setNeighborhood(form.getNeighborhood().trim());
        address.setCity(form.getCity().trim());
        address.setState(form.getState().trim().toUpperCase());
        address.setDefaultAddress(shouldBeDefault);

        if (isUpdate) {
            addressDAO.atualizar(address);
            return address;
        }
        return addressDAO.inserir(address);
    }

    @Transactional
    public void deleteAddress(Customer customer, Long addressId) {
        Address address = addressDAO.buscarPorIdECliente(addressId, customer.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Endereço não encontrado."));
        addressDAO.excluir(address.getId(), customer.getId());
    }
}
