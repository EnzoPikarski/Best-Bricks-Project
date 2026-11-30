package com.projeto.Best.Bricks.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class ProfileUpdateForm {

    @NotBlank(message = "Informe o nome completo.")
    @Size(min = 3, max = 120)
    private String fullName;

    @NotBlank(message = "Informe o telefone.")
    @Size(min = 10, max = 20)
    private String phone;

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
}
