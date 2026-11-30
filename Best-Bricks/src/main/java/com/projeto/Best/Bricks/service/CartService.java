package com.projeto.Best.Bricks.service;

import com.projeto.Best.Bricks.dao.CartDAO;
import com.projeto.Best.Bricks.dao.ProductDAO;
import com.projeto.Best.Bricks.exception.InsufficientStockException;
import com.projeto.Best.Bricks.exception.InvalidOperationException;
import com.projeto.Best.Bricks.exception.ResourceNotFoundException;
import com.projeto.Best.Bricks.model.Cart;
import com.projeto.Best.Bricks.model.CartItem;
import com.projeto.Best.Bricks.model.Customer;
import com.projeto.Best.Bricks.model.Product;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class CartService {

    private final CartDAO cartDAO;
    private final ProductDAO productDAO;

    public CartService(CartDAO cartDAO, ProductDAO productDAO) {
        this.cartDAO = cartDAO;
        this.productDAO = productDAO;
    }

    @Transactional
    public Cart getOrCreateCart(Customer customer, String sessionToken) {
        Cart cart;
        if (customer != null) {
            cart = cartDAO.buscarPorClienteId(customer.getId()).orElseGet(() -> {
                Cart c = new Cart();
                c.setCustomer(customer);
                return cartDAO.inserirCarrinho(c);
            });
            cart.setCustomer(customer);
        } else {
            cart = cartDAO.buscarPorSessionToken(sessionToken).orElseGet(() -> {
                Cart c = new Cart();
                c.setSessionToken(sessionToken);
                return cartDAO.inserirCarrinho(c);
            });
        }
        return cart;
    }

    @Transactional(readOnly = true)
    public int getCartItemCount(Customer customer, String sessionToken) {
        if (customer != null) {
            return cartDAO.somarQuantidadeItensPorCliente(customer.getId());
        }
        if (sessionToken != null && !sessionToken.isBlank()) {
            return cartDAO.somarQuantidadeItensPorSessao(sessionToken);
        }
        return 0;
    }

    @Transactional
    public Cart addItem(Customer customer, String sessionToken, Long productId, int quantity) {
        if (quantity < 1) {
            throw new InvalidOperationException("A quantidade deve ser de pelo menos 1 unidade.");
        }

        Product product = productDAO.buscarPorId(productId)
                .filter(Product::isActive)
                .orElseThrow(() -> new ResourceNotFoundException("Produto não disponível no catálogo."));

        Cart cart = getOrCreateCart(customer, sessionToken);
        Optional<CartItem> existingOpt = cart.getItems().stream()
                .filter(i -> i.getProduct().getId().equals(productId))
                .findFirst();

        int newQuantity = existingOpt.map(i -> i.getQuantity() + quantity).orElse(quantity);
        if (product.getStockQuantity() <= 0) {
            throw new InsufficientStockException("O conjunto " + product.getName() + " está sem estoque no momento.");
        }
        if (newQuantity > product.getStockQuantity()) {
            throw new InsufficientStockException(
                    "Quantidade solicitada excede o estoque disponível (" + product.getStockQuantity() + " un.) para " + product.getName() + ".");
        }

        if (existingOpt.isPresent()) {
            cartDAO.atualizarQuantidadeItem(cart.getId(), productId, newQuantity);
        } else {
            cartDAO.inserirItem(cart.getId(), productId, quantity);
        }

        return getOrCreateCart(customer, sessionToken);
    }

    @Transactional
    public Cart updateQuantity(Customer customer, String sessionToken, Long productId, int quantity) {
        Cart cart = getOrCreateCart(customer, sessionToken);
        CartItem item = cart.getItems().stream()
                .filter(i -> i.getProduct().getId().equals(productId))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Item não encontrado no carrinho."));

        if (quantity <= 0) {
            cartDAO.removerItem(cart.getId(), productId);
        } else {
            Product product = item.getProduct();
            if (quantity > product.getStockQuantity()) {
                throw new InsufficientStockException(
                        "Estoque máximo disponível para " + product.getName() + ": " + product.getStockQuantity() + " unidade(s).");
            }
            cartDAO.atualizarQuantidadeItem(cart.getId(), productId, quantity);
        }

        return getOrCreateCart(customer, sessionToken);
    }

    @Transactional
    public Cart removeItem(Customer customer, String sessionToken, Long productId) {
        Cart cart = getOrCreateCart(customer, sessionToken);
        cartDAO.removerItem(cart.getId(), productId);
        return getOrCreateCart(customer, sessionToken);
    }

    @Transactional
    public void mergeGuestCartIntoCustomer(String sessionToken, Customer customer) {
        if (sessionToken == null || sessionToken.isBlank() || customer == null) {
            return;
        }
        Optional<Cart> guestCartOpt = cartDAO.buscarPorSessionToken(sessionToken);
        if (guestCartOpt.isEmpty() || guestCartOpt.get().getItems().isEmpty()) {
            return;
        }

        Cart guestCart = guestCartOpt.get();
        Cart customerCart = getOrCreateCart(customer, null);

        for (CartItem guestItem : guestCart.getItems()) {
            Product product = guestItem.getProduct();
            if (!product.isActive() || product.getStockQuantity() <= 0) {
                continue;
            }
            Optional<CartItem> existingOpt = customerCart.getItems().stream()
                    .filter(i -> i.getProduct().getId().equals(product.getId()))
                    .findFirst();

            if (existingOpt.isPresent()) {
                int merged = Math.min(existingOpt.get().getQuantity() + guestItem.getQuantity(), product.getStockQuantity());
                cartDAO.atualizarQuantidadeItem(customerCart.getId(), product.getId(), merged);
            } else {
                int qty = Math.min(guestItem.getQuantity(), product.getStockQuantity());
                cartDAO.inserirItem(customerCart.getId(), product.getId(), qty);
            }
        }

        cartDAO.excluirCarrinho(guestCart.getId());
    }

    @Transactional
    public void clearCart(Cart cart) {
        cartDAO.limparItens(cart.getId());
        cart.getItems().clear();
    }
}
