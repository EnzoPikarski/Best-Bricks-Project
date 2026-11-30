package com.projeto.Best.Bricks.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class RegisterRequest {

    @NotBlank(message = "Informe o nome completo.")
    @Size(min = 3, max = 120, message = "O nome deve ter entre 3 e 120 caracteres.")
    private String fullName;

    @NotBlank(message = "Informe o e-mail.")
    @Email(message = "Informe um e-mail válido.")
    @Size(max = 150)
    private String email;

    @NotBlank(message = "Informe o CPF.")
    @Pattern(regexp = "^(\\d{3}\\.?\\d{3}\\.?\\d{3}-?\\d{2})$", message = "CPF inválido. Use 11 dígitos ou o formato 000.000.000-00.")
    private String cpf;

    @NotBlank(message = "Informe o telefone.")
    @Size(min = 10, max = 20, message = "Telefone inválido.")
    private String phone;

    @NotBlank(message = "Informe uma senha.")
    @Size(min = 6, max = 100, message = "A senha deve ter pelo menos 6 caracteres.")
    private String password;

    @NotBlank(message = "Confirme a senha.")
    private String confirmPassword;

    @NotBlank(message = "Informe o CEP.")
    @Pattern(regexp = "^\\d{5}-?\\d{3}$", message = "CEP inválido. Use 00000-000.")
    private String zipCode;

    @NotBlank(message = "Informe a rua/logradouro.")
    @Size(max = 150)
    private String street;

    @NotBlank(message = "Informe o número.")
    @Size(max = 20)
    private String number;

    @Size(max = 80)
    private String complement;

    @NotBlank(message = "Informe o bairro.")
    @Size(max = 80)
    private String neighborhood;

    @NotBlank(message = "Informe a cidade.")
    @Size(max = 80)
    private String city;

    @NotBlank(message = "Informe a UF.")
    @Pattern(regexp = "^[A-Za-z]{2}$", message = "UF inválida (ex.: SP).")
    private String state;

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getCpf() { return cpf; }
    public void setCpf(String cpf) { this.cpf = cpf; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getConfirmPassword() { return confirmPassword; }
    public void setConfirmPassword(String confirmPassword) { this.confirmPassword = confirmPassword; }

    public String getZipCode() { return zipCode; }
    public void setZipCode(String zipCode) { this.zipCode = zipCode; }

    public String getStreet() { return street; }
    public void setStreet(String street) { this.street = street; }

    public String getNumber() { return number; }
    public void setNumber(String number) { this.number = number; }

    public String getComplement() { return complement; }
    public void setComplement(String complement) { this.complement = complement; }

    public String getNeighborhood() { return neighborhood; }
    public void setNeighborhood(String neighborhood) { this.neighborhood = neighborhood; }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

    public String getState() { return state; }
    public void setState(String state) { this.state = state; }
}
