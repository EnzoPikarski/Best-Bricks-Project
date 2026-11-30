package com.projeto.Best.Bricks.service;

import com.projeto.Best.Bricks.dao.AddressDAO;
import com.projeto.Best.Bricks.dao.OrderDAO;
import com.projeto.Best.Bricks.dao.PaymentDAO;
import com.projeto.Best.Bricks.dao.ProductDAO;
import com.projeto.Best.Bricks.dto.CheckoutForm;
import com.projeto.Best.Bricks.exception.InsufficientStockException;
import com.projeto.Best.Bricks.exception.InvalidOperationException;
import com.projeto.Best.Bricks.exception.ResourceNotFoundException;
import com.projeto.Best.Bricks.model.Address;
import com.projeto.Best.Bricks.model.Cart;
import com.projeto.Best.Bricks.model.CartItem;
import com.projeto.Best.Bricks.model.Customer;
import com.projeto.Best.Bricks.model.CustomerOrder;
import com.projeto.Best.Bricks.model.OrderItem;
import com.projeto.Best.Bricks.model.OrderStatus;
import com.projeto.Best.Bricks.model.Payment;
import com.projeto.Best.Bricks.model.Product;
import com.projeto.Best.Bricks.pagamento.GerenciadorPagamentos;
import com.projeto.Best.Bricks.pagamento.ProcessadorPagamentoPix;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

@Service
public class OrderService {

    private static final DateTimeFormatter ORDER_DATE_FMT = DateTimeFormatter.ofPattern("yyyyMMdd");

    private final OrderDAO orderDAO;
    private final PaymentDAO paymentDAO;
    private final AddressDAO addressDAO;
    private final ProductDAO productDAO;
    private final CartService cartService;
    private final GerenciadorPagamentos gerenciadorPagamentos;
    private final ProcessadorPagamentoPix processadorPix;

    public OrderService(OrderDAO orderDAO,
                        PaymentDAO paymentDAO,
                        AddressDAO addressDAO,
                        ProductDAO productDAO,
                        CartService cartService,
                        GerenciadorPagamentos gerenciadorPagamentos,
                        ProcessadorPagamentoPix processadorPix) {
        this.orderDAO = orderDAO;
        this.paymentDAO = paymentDAO;
        this.addressDAO = addressDAO;
        this.productDAO = productDAO;
        this.cartService = cartService;
        this.gerenciadorPagamentos = gerenciadorPagamentos;
        this.processadorPix = processadorPix;
    }

    @Transactional
    public CustomerOrder placeOrder(Customer customer, CheckoutForm form) {
        Cart cart = cartService.getOrCreateCart(customer, null);
        if (cart.getItems().isEmpty()) {
            throw new InvalidOperationException("Seu carrinho está vazio.");
        }

        Address shippingAddress = addressDAO.buscarPorIdECliente(form.getAddressId(), customer.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Endereço de entrega inválido."));

        // Validacao polimorfica do meio de pagamento escolhido (POO - Aulas 8 e 9)
        gerenciadorPagamentos.validarCheckout(form);

        CustomerOrder order = new CustomerOrder();
        order.setOrderNumber(generateOrderNumber());
        order.setCustomer(customer);
        order.setShippingRecipientName(shippingAddress.getRecipientName());
        order.setShippingZipCode(shippingAddress.getZipCode());
        order.setShippingStreet(shippingAddress.getStreet());
        order.setShippingNumber(shippingAddress.getNumber());
        order.setShippingComplement(shippingAddress.getComplement());
        order.setShippingNeighborhood(shippingAddress.getNeighborhood());
        order.setShippingCity(shippingAddress.getCity());
        order.setShippingState(shippingAddress.getState());

        BigDecimal officialSubtotal = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        BigDecimal totalAmount = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);

        for (CartItem cartItem : cart.getItems()) {
            Product product = productDAO.buscarPorId(cartItem.getProduct().getId())
                    .filter(Product::isActive)
                    .orElseThrow(() -> new ResourceNotFoundException("Produto não está mais disponível."));

            if (product.getStockQuantity() < cartItem.getQuantity()) {
                throw new InsufficientStockException(
                        "Estoque insuficiente para " + product.getName() + " (disponível: " + product.getStockQuantity() + ").");
            }

            int novoEstoque = product.getStockQuantity() - cartItem.getQuantity();
            product.setStockQuantity(novoEstoque);
            productDAO.atualizarEstoque(product.getId(), novoEstoque);

            BigDecimal officialUnit = product.getOfficialPrice().setScale(2, RoundingMode.HALF_UP);
            BigDecimal bestBricksUnit = product.getBestBricksPrice().setScale(2, RoundingMode.HALF_UP);
            BigDecimal lineTotal = bestBricksUnit.multiply(BigDecimal.valueOf(cartItem.getQuantity()))
                    .setScale(2, RoundingMode.HALF_UP);
            BigDecimal officialLine = officialUnit.multiply(BigDecimal.valueOf(cartItem.getQuantity()))
                    .setScale(2, RoundingMode.HALF_UP);

            officialSubtotal = officialSubtotal.add(officialLine);
            totalAmount = totalAmount.add(lineTotal);

            OrderItem orderItem = new OrderItem();
            orderItem.setOrder(order);
            orderItem.setProduct(product);
            orderItem.setProductNameSnapshot(product.getName());
            orderItem.setSkuSnapshot(product.getSku());
            orderItem.setImageUrlSnapshot(product.getPrimaryImageUrl());
            orderItem.setOfficialUnitPriceSnapshot(officialUnit);
            orderItem.setUnitPriceSnapshot(bestBricksUnit);
            orderItem.setQuantity(cartItem.getQuantity());
            orderItem.setLineTotal(lineTotal);
            order.getItems().add(orderItem);
        }

        BigDecimal discountTotal = officialSubtotal.subtract(totalAmount).setScale(2, RoundingMode.HALF_UP);
        order.setOfficialSubtotal(officialSubtotal);
        order.setDiscountTotal(discountTotal);
        order.setTotalAmount(totalAmount);

        // Execucao polimorfica via referencia da classe-base ProcessadorPagamento
        Payment payment = gerenciadorPagamentos.executarProcessamento(order, form);
        order.setPayment(payment);

        CustomerOrder saved = orderDAO.inserirPedidoCompleto(order);
        cartService.clearCart(cart);
        return saved;
    }

    @Transactional
    public CustomerOrder simulatePixConfirmation(String orderNumber, Customer customer) {
        CustomerOrder order = findCustomerOrder(orderNumber, customer);
        processadorPix.confirmarPagamentoSimulado(order);
        paymentDAO.atualizarStatusEPagamento(
                order.getPayment().getId(),
                order.getPayment().getStatus(),
                order.getPayment().getPaidAt()
        );
        orderDAO.atualizarStatus(order.getId(), order.getStatus());
        return order;
    }

    @Transactional(readOnly = true)
    public List<CustomerOrder> findCustomerOrders(Customer customer) {
        return orderDAO.listarPorCliente(customer.getId());
    }

    @Transactional(readOnly = true)
    public CustomerOrder findCustomerOrder(String orderNumber, Customer customer) {
        return orderDAO.buscarPorNumeroECliente(orderNumber, customer.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Pedido não encontrado."));
    }

    @Transactional(readOnly = true)
    public List<CustomerOrder> findAllOrders() {
        return orderDAO.listarTodosMaisRecentes();
    }

    @Transactional(readOnly = true)
    public CustomerOrder findById(Long id) {
        return orderDAO.buscarPorId(id)
                .orElseThrow(() -> new ResourceNotFoundException("Pedido não encontrado."));
    }

    @Transactional
    public void updateOrderStatus(Long orderId, OrderStatus newStatus) {
        CustomerOrder order = findById(orderId);
        order.setStatus(newStatus);
        orderDAO.atualizarStatus(order.getId(), newStatus);
    }

    private String generateOrderNumber() {
        String datePart = LocalDateTime.now().format(ORDER_DATE_FMT);
        String randomPart = UUID.randomUUID().toString().substring(0, 6).toUpperCase();
        return "BB-" + datePart + "-" + randomPart;
    }
}
