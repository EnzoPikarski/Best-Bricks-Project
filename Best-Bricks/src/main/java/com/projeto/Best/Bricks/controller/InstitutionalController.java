package com.projeto.Best.Bricks.controller;

import com.projeto.Best.Bricks.dto.ContactForm;
import com.projeto.Best.Bricks.service.ContactService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class InstitutionalController {

    private final ContactService contactService;

    public InstitutionalController(ContactService contactService) {
        this.contactService = contactService;
    }

    @GetMapping("/sobre")
    public String about() {
        return "institutional/about";
    }

    @GetMapping("/contato")
    public String contactForm(Model model) {
        if (!model.containsAttribute("contactForm")) {
            model.addAttribute("contactForm", new ContactForm());
        }
        return "institutional/contact";
    }

    @PostMapping("/contato")
    public String submitContact(@Valid @ModelAttribute("contactForm") ContactForm form,
                                BindingResult bindingResult,
                                RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            return "institutional/contact";
        }
        contactService.submit(form);
        redirectAttributes.addFlashAttribute("successMessage",
                "Mensagem recebida e registrada! Nossa equipe responderá em breve.");
        return "redirect:/contato";
    }

    @GetMapping("/privacidade")
    public String privacy() {
        return "institutional/privacy";
    }

    @GetMapping("/termos")
    public String terms() {
        return "institutional/terms";
    }

    @GetMapping("/faq")
    public String faq() {
        return "institutional/faq";
    }
}
