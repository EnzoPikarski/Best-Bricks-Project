package com.projeto.Best.Bricks.service;

import com.projeto.Best.Bricks.dao.CategoryDAO;
import com.projeto.Best.Bricks.dao.ContactMessageDAO;
import com.projeto.Best.Bricks.dao.ProductDAO;
import com.projeto.Best.Bricks.dto.CatalogFilter;
import com.projeto.Best.Bricks.dto.CategoryForm;
import com.projeto.Best.Bricks.dto.CheckoutForm;
import com.projeto.Best.Bricks.dto.ContactForm;
import com.projeto.Best.Bricks.dto.ProductForm;
import com.projeto.Best.Bricks.dto.RegisterRequest;
import com.projeto.Best.Bricks.exception.DuplicateResourceException;
import com.projeto.Best.Bricks.exception.InsufficientStockException;
import com.projeto.Best.Bricks.model.Address;
import com.projeto.Best.Bricks.model.Cart;
import com.projeto.Best.Bricks.model.Category;
import com.projeto.Best.Bricks.model.ContactMessage;
import com.projeto.Best.Bricks.model.Customer;
import com.projeto.Best.Bricks.model.CustomerOrder;
import com.projeto.Best.Bricks.model.OrderStatus;
import com.projeto.Best.Bricks.model.PaymentMethod;
import com.projeto.Best.Bricks.model.PaymentStatus;
import com.projeto.Best.Bricks.model.Product;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@Transactional
class JdbcPersistenceAndBusinessFlowTest {

    @Autowired private CategoryDAO categoryDAO;
    @Autowired private ProductDAO productDAO;
    @Autowired private ContactMessageDAO contactMessageDAO;
    @Autowired private CategoryService categoryService;
    @Autowired private ProductService productService;
    @Autowired private CustomerService customerService;
    @Autowired private CartService cartService;
    @Autowired private OrderService orderService;
    @Autowired private ContactService contactService;

    @Test
    void devePossuir16Linhas96ProdutosEDescontoDe10PorCentoNoPostgresql() {
        List<Category> categories = categoryDAO.listarAtivasOrdenadas();
        assertThat(categories).hasSize(16);

        List<Product> products = productDAO.listarTodosOrdenadosPorIdDesc();
        assertThat(products).hasSize(96);

        for (Category cat : categories) {
            assertThat(productDAO.contarPorCategoria(cat.getId())).isEqualTo(6L);
        }

        for (Product product : products) {
            BigDecimal expected = product.getOfficialPrice()
                    .multiply(new BigDecimal("0.90"))
                    .setScale(2, RoundingMode.HALF_UP);
            assertThat(product.getBestBricksPrice()).isEqualByComparingTo(expected);
            assertThat(product.getImages()).hasSizeGreaterThanOrEqualTo(2);
        }
    }

    @Test
    void deveExecutarCrudCompletoDeCategoriaEProdutoViaJdbc() {
        CategoryForm catForm = new CategoryForm();
        catForm.setName("LEGO Teste JDBC");
        catForm.setDescription("Linha temporaria para teste transacional com rollback.");
        catForm.setDisplayOrder(99);
        catForm.setActive(true);
        Category savedCat = categoryService.save(catForm);
        assertThat(savedCat.getId()).isNotNull();

        ProductForm prodForm = new ProductForm();
        prodForm.setCategoryId(savedCat.getId());
        prodForm.setSku("JDBC-99901");
        prodForm.setName("Nave Teste JDBC");
        prodForm.setDescription("Produto criado para validar INSERT, SELECT, UPDATE e DELETE manuais.");
        prodForm.setPieceCount(350);
        prodForm.setRecommendedAge("8+");
        prodForm.setMinAge(8);
        prodForm.setOfficialPrice(new BigDecimal("200.00"));
        prodForm.setStockQuantity(12);
        prodForm.setActive(true);
        prodForm.setDataStatus("VERIFIED");
        prodForm.setImageUrlsText("https://example.com/img1.jpg\nhttps://example.com/img2.jpg");

        Product savedProd = productService.saveProduct(prodForm);
        assertThat(savedProd.getId()).isNotNull();
        assertThat(savedProd.getBestBricksPrice()).isEqualByComparingTo("180.00");
        assertThat(savedProd.getImages()).hasSize(2);

        // UPDATE estoque
        productService.updateStock(savedProd.getId(), 7);
        Product reloaded = productService.findById(savedProd.getId());
        assertThat(reloaded.getStockQuantity()).isEqualTo(7);

        // Busca filtrada SQL
        CatalogFilter filter = new CatalogFilter();
        filter.setQ("JDBC-99901");
        filter.setCategory(savedCat.getSlug());
        filter.setAvailableOnly(true);
        assertThat(productService.searchCatalog(filter)).hasSize(1);

        // DELETE produto e categoria
        productService.deleteProduct(savedProd.getId());
        assertThat(productDAO.buscarPorSku("JDBC-99901")).isEmpty();

        categoryService.delete(savedCat.getId());
        assertThat(categoryDAO.buscarPorId(savedCat.getId())).isEmpty();
    }

    @Test
    void deveExecutarCadastroCarrinhoCheckoutCartaoEAtualizacaoDeEstoqueViaJdbc() {
        RegisterRequest req = new RegisterRequest();
        req.setFullName("Ana Construtora JDBC");
        req.setEmail("ana.jdbc.test@bestbricks.local");
        req.setCpf("12345678909");
        req.setPhone("(11) 98888-7777");
        req.setPassword("SenhaForte123");
        req.setConfirmPassword("SenhaForte123");
        req.setZipCode("01310-100");
        req.setStreet("Av. Paulista");
        req.setNumber("1000");
        req.setNeighborhood("Bela Vista");
        req.setCity("São Paulo");
        req.setState("SP");

        Customer customer = customerService.register(req);
        assertThat(customer.getId()).isNotNull();
        assertThat(customer.getPasswordHash()).startsWith("$2");

        // Bloqueia e-mail duplicado
        assertThatThrownBy(() -> customerService.register(req))
                .isInstanceOf(DuplicateResourceException.class);

        Product sample = productDAO.buscarPorSku("75375").orElseThrow();
        int initialStock = sample.getStockQuantity();

        // Bloqueia quantidade acima do estoque
        assertThatThrownBy(() -> cartService.addItem(customer, null, sample.getId(), initialStock + 5))
                .isInstanceOf(InsufficientStockException.class);

        // Carrinho visitante + merge no login
        String guestToken = "guest-jdbc-token-001";
        cartService.addItem(null, guestToken, sample.getId(), 1);
        cartService.mergeGuestCartIntoCustomer(guestToken, customer);

        Cart customerCart = cartService.getOrCreateCart(customer, null);
        assertThat(customerCart.getTotalQuantity()).isEqualTo(1);

        List<Address> addresses = customerService.findAddresses(customer);
        assertThat(addresses).hasSize(1);

        CheckoutForm checkout = new CheckoutForm();
        checkout.setAddressId(addresses.get(0).getId());
        checkout.setPaymentMethod(PaymentMethod.CREDIT_CARD);
        checkout.setInstallments(4);
        checkout.setCardHolderName("ANA CONSTRUTORA");
        checkout.setCardNumber("5500 0000 0000 4321");
        checkout.setCardExpiry("10/28");
        checkout.setCardCvv("456");

        CustomerOrder order = orderService.placeOrder(customer, checkout);
        assertThat(order.getId()).isNotNull();
        assertThat(order.getStatus()).isEqualTo(OrderStatus.PAID);
        assertThat(order.getPayment().getStatus()).isEqualTo(PaymentStatus.SIMULATED_APPROVED);
        assertThat(order.getPayment().getCardBrand()).isEqualTo("Mastercard");
        assertThat(order.getPayment().getCardLast4()).isEqualTo("4321");

        // Estoque decrementado e carrinho esvaziado
        assertThat(productDAO.buscarPorSku("75375").orElseThrow().getStockQuantity()).isEqualTo(initialStock - 1);
        assertThat(cartService.getCartItemCount(customer, null)).isEqualTo(0);

        // Mensagem de contato INSERT + UPDATE resolved
        ContactForm contactForm = new ContactForm();
        contactForm.setName("Ana");
        contactForm.setEmail("ana.jdbc.test@bestbricks.local");
        contactForm.setSubject("Teste JDBC");
        contactForm.setMessage("Mensagem de validacao da persistencia JDBC.");
        ContactMessage savedMsg = contactService.submit(contactForm);
        assertThat(savedMsg.isResolved()).isFalse();

        contactService.toggleResolved(savedMsg.getId());
        assertThat(contactMessageDAO.buscarPorId(savedMsg.getId()).orElseThrow().isResolved()).isTrue();
    }
}
