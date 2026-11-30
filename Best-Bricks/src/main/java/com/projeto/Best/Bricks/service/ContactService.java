package com.projeto.Best.Bricks.service;

import com.projeto.Best.Bricks.dao.ContactMessageDAO;
import com.projeto.Best.Bricks.dto.ContactForm;
import com.projeto.Best.Bricks.exception.ResourceNotFoundException;
import com.projeto.Best.Bricks.model.ContactMessage;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ContactService {

    private final ContactMessageDAO contactMessageDAO;

    public ContactService(ContactMessageDAO contactMessageDAO) {
        this.contactMessageDAO = contactMessageDAO;
    }

    @Transactional
    public ContactMessage submit(ContactForm form) {
        ContactMessage msg = new ContactMessage();
        msg.setName(form.getName().trim());
        msg.setEmail(form.getEmail().trim().toLowerCase());
        msg.setPhone(form.getPhone() != null ? form.getPhone().trim() : null);
        msg.setSubject(form.getSubject().trim());
        msg.setMessage(form.getMessage().trim());
        msg.setResolved(false);
        return contactMessageDAO.inserir(msg);
    }

    @Transactional(readOnly = true)
    public List<ContactMessage> findAll() {
        return contactMessageDAO.listarTodasMaisRecentes();
    }

    @Transactional
    public void toggleResolved(Long id) {
        ContactMessage msg = contactMessageDAO.buscarPorId(id)
                .orElseThrow(() -> new ResourceNotFoundException("Mensagem não encontrada."));
        boolean novoStatus = !msg.isResolved();
        msg.setResolved(novoStatus);
        contactMessageDAO.atualizarResolvida(id, novoStatus);
    }
}
