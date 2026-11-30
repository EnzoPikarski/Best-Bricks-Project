package com.projeto.Best.Bricks.controller;

import com.projeto.Best.Bricks.dao.ContactMessageDAO;
import com.projeto.Best.Bricks.dao.ProductDAO;
import com.projeto.Best.Bricks.dto.CheckoutForm;
import com.projeto.Best.Bricks.model.Product;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class WebMvcAndSecurityIntegrationTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ProductDAO productDAO;
    @Autowired private ContactMessageDAO contactMessageDAO;

    @Test
    void deveCarregarPaginasPublicasEProtegerRotasPrivadasEAdmin() throws Exception {
        mockMvc.perform(get("/")).andExpect(status().isOk());
        mockMvc.perform(get("/catalogo")).andExpect(status().isOk());
        mockMvc.perform(get("/linhas")).andExpect(status().isOk());
        mockMvc.perform(get("/sobre")).andExpect(status().isOk());
        mockMvc.perform(get("/contato")).andExpect(status().isOk());
        mockMvc.perform(get("/faq")).andExpect(status().isOk());
        mockMvc.perform(get("/privacidade")).andExpect(status().isOk());
        mockMvc.perform(get("/termos")).andExpect(status().isOk());

        mockMvc.perform(get("/conta"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/entrar"));

        mockMvc.perform(get("/admin"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/entrar"));
    }

    @Test
    @WithMockUser(username = "cliente@bestbricks.local", roles = "CUSTOMER")
    void deveBloquearClienteNoPainelAdministrativo() throws Exception {
        mockMvc.perform(get("/admin"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "admin@bestbricks.local", roles = "ADMIN")
    void devePermitirAdminAcessarPainelCompleto() throws Exception {
        mockMvc.perform(get("/admin")).andExpect(status().isOk());
        mockMvc.perform(get("/admin/produtos")).andExpect(status().isOk());
        mockMvc.perform(get("/admin/categorias")).andExpect(status().isOk());
        mockMvc.perform(get("/admin/pedidos")).andExpect(status().isOk());
        mockMvc.perform(get("/admin/clientes")).andExpect(status().isOk());
        mockMvc.perform(get("/admin/mensagens")).andExpect(status().isOk());
    }

    @Test
    void deveExecutarFluxoCompletoE2eCadastroLoginCarrinhoCheckoutPixEAdminCrud() throws Exception {
        Product sample = productDAO.buscarPorSku("75375").orElseThrow();
        int initialStock = sample.getStockQuantity();

        // 1. Detalhe do produto
        mockMvc.perform(get("/produto/" + sample.getSlug()))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Millennium Falcon")))
                .andExpect(content().string(containsString("gallery-thumb")));

        // 2. Carrinho visitante
        MvcResult cartRes = mockMvc.perform(post("/carrinho/adicionar")
                        .with(csrf())
                        .param("productId", sample.getId().toString())
                        .param("quantity", "1"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/carrinho"))
                .andReturn();
        MockHttpSession session = (MockHttpSession) cartRes.getRequest().getSession(false);

        // 3. Cadastro
        mockMvc.perform(post("/cadastro")
                        .with(csrf())
                        .param("fullName", "João Construtor JDBC")
                        .param("email", "joao.e2e.jdbc@bestbricks.local")
                        .param("cpf", "32165498700")
                        .param("phone", "(11) 97777-6666")
                        .param("password", "BrickPass123")
                        .param("confirmPassword", "BrickPass123")
                        .param("zipCode", "04538-132")
                        .param("street", "Av. Brigadeiro Faria Lima")
                        .param("number", "3477")
                        .param("neighborhood", "Itaim Bibi")
                        .param("city", "São Paulo")
                        .param("state", "SP"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/entrar"));

        // 4. Login mesclando carrinho visitante
        MvcResult loginRes = mockMvc.perform(post("/entrar")
                        .session(session)
                        .with(csrf())
                        .param("email", "joao.e2e.jdbc@bestbricks.local")
                        .param("password", "BrickPass123"))
                .andExpect(status().is3xxRedirection())
                .andReturn();
        MockHttpSession authSession = (MockHttpSession) loginRes.getRequest().getSession(false);

        // 5. Checkout
        MvcResult checkoutPage = mockMvc.perform(get("/checkout").session(authSession))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Millennium Falcon")))
                .andReturn();
        CheckoutForm form = (CheckoutForm) checkoutPage.getModelAndView().getModel().get("checkoutForm");
        assertThat(form.getAddressId()).isNotNull();

        // 6. Finalizacao PIX
        MvcResult orderRes = mockMvc.perform(post("/checkout/finalizar")
                        .session(authSession)
                        .with(csrf())
                        .param("addressId", form.getAddressId().toString())
                        .param("paymentMethod", "PIX")
                        .param("installments", "1"))
                .andExpect(status().is3xxRedirection())
                .andReturn();
        String redirectLocation = orderRes.getResponse().getRedirectedUrl();
        assertThat(redirectLocation).startsWith("/pedidos/BB-");

        // 7. Confirmacao com QR Code PNG Base64 e simulacao PIX
        mockMvc.perform(get(redirectLocation).session(authSession))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("data:image/png;base64,")))
                .andExpect(content().string(containsString("BEST BRICKS")));

        mockMvc.perform(post(redirectLocation + "/simular-pix")
                        .session(authSession)
                        .with(csrf()))
                .andExpect(status().is3xxRedirection());

        assertThat(productDAO.buscarPorSku("75375").orElseThrow().getStockQuantity()).isEqualTo(initialStock - 1);

        // 8. Admin cria e exclui produto via HTTP
        mockMvc.perform(post("/admin/produtos/salvar")
                        .with(user("admin@bestbricks.local").roles("ADMIN"))
                        .with(csrf())
                        .param("categoryId", sample.getCategory().getId().toString())
                        .param("sku", "99887")
                        .param("name", "Set Admin JDBC E2E")
                        .param("description", "Teste de CRUD via painel admin JDBC.")
                        .param("pieceCount", "150")
                        .param("recommendedAge", "7+")
                        .param("minAge", "7")
                        .param("officialPrice", "100.00")
                        .param("stockQuantity", "5")
                        .param("active", "true")
                        .param("dataStatus", "VERIFIED"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/produtos"));

        Product created = productDAO.buscarPorSku("99887").orElseThrow();
        assertThat(created.getBestBricksPrice()).isEqualByComparingTo("90.00");

        mockMvc.perform(post("/admin/produtos/" + created.getId() + "/excluir")
                        .with(user("admin@bestbricks.local").roles("ADMIN"))
                        .with(csrf()))
                .andExpect(status().is3xxRedirection());
        assertThat(productDAO.buscarPorSku("99887")).isEmpty();

        // 9. Formulario de contato com CSRF
        int beforeCount = contactMessageDAO.listarTodasMaisRecentes().size();
        mockMvc.perform(post("/contato")
                        .with(csrf())
                        .param("name", "Carlos Silva")
                        .param("email", "carlos@exemplo.com")
                        .param("phone", "(11) 99999-0000")
                        .param("subject", "Dúvida catálogo JDBC")
                        .param("message", "Gostaria de confirmar o funcionamento da loja."))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/contato"));
        assertThat(contactMessageDAO.listarTodasMaisRecentes()).hasSize(beforeCount + 1);
    }
}
