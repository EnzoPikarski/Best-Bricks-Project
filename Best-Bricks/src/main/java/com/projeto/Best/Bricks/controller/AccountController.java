package com.projeto.Best.Bricks.controller;

import com.projeto.Best.Bricks.dto.AddressForm;
import com.projeto.Best.Bricks.dto.ProfileUpdateForm;
import com.projeto.Best.Bricks.model.Customer;
import com.projeto.Best.Bricks.service.CustomerService;
import com.projeto.Best.Bricks.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/conta")
public class AccountController {

    private final CustomerService customerService;
    private final OrderService orderService;

    public AccountController(CustomerService customerService, OrderService orderService) {
        this.customerService = customerService;
        this.orderService = orderService;
    }

    @GetMapping
    public String dashboard(Authentication authentication, Model model) {
        Customer customer = customerService.findByEmail(authentication.getName());
        ProfileUpdateForm profileForm = new ProfileUpdateForm();
        profileForm.setFullName(customer.getFullName());
        profileForm.setPhone(customer.getPhone());

        model.addAttribute("customer", customer);
        model.addAttribute("profileForm", profileForm);
        model.addAttribute("addressForm", new AddressForm());
        model.addAttribute("addresses", customerService.findAddresses(customer));
        model.addAttribute("orders", orderService.findCustomerOrders(customer));
        return "account/index";
    }

    @PostMapping("/perfil")
    public String updateProfile(@Valid @ModelAttribute("profileForm") ProfileUpdateForm form,
                                BindingResult bindingResult,
                                Authentication authentication,
                                RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Verifique os dados informados.");
            return "redirect:/conta";
        }
        Customer customer = customerService.findByEmail(authentication.getName());
        customerService.updateProfile(customer, form);
        redirectAttributes.addFlashAttribute("successMessage", "Dados cadastrais atualizados.");
        return "redirect:/conta";
    }

    @PostMapping("/enderecos")
    public String saveAddress(@Valid @ModelAttribute("addressForm") AddressForm form,
                              BindingResult bindingResult,
                              Authentication authentication,
                              RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Preencha corretamente todos os campos do endereço.");
            return "redirect:/conta";
        }
        Customer customer = customerService.findByEmail(authentication.getName());
        customerService.saveAddress(customer, form);
        redirectAttributes.addFlashAttribute("successMessage", "Endereço salvo com sucesso.");
        return "redirect:/conta";
    }

    @PostMapping("/enderecos/{id}/excluir")
    public String deleteAddress(@PathVariable Long id,
                                Authentication authentication,
                                RedirectAttributes redirectAttributes) {
        Customer customer = customerService.findByEmail(authentication.getName());
        customerService.deleteAddress(customer, id);
        redirectAttributes.addFlashAttribute("successMessage", "Endereço removido.");
        return "redirect:/conta";
    }
}
