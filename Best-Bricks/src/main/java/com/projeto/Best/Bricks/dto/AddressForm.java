package com.projeto.Best.Bricks.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class AddressForm {

    private Long id;

    @NotBlank(message = "Informe um rótulo (ex.: Casa).")
    @Size(max = 40)
    private String label = "Casa";

    @NotBlank(message = "Informe o nome do destinatário.")
    @Size(max = 120)
    private String recipientName;

    @NotBlank(message = "Informe o CEP.")
    @Pattern(regexp = "^\\d{5}-?\\d{3}$", message = "CEP inválido.")
    private String zipCode;

    @NotBlank(message = "Informe o logradouro.")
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
    @Pattern(regexp = "^[A-Za-z]{2}$", message = "UF inválida.")
    private String state;

    private boolean defaultAddress = false;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getLabel() { return label; }
    public void setLabel(String label) { this.label = label; }

    public String getRecipientName() { return recipientName; }
    public void setRecipientName(String recipientName) { this.recipientName = recipientName; }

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

    public boolean isDefaultAddress() { return defaultAddress; }
    public void setDefaultAddress(boolean defaultAddress) { this.defaultAddress = defaultAddress; }
}
