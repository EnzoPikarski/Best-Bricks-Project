package com.projeto.Best.Bricks.model;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class CartItem {

    private Long id;
    private Long cartId;
    private Cart cart;
    private Long productId;
    private Product product;
    private int quantity = 1;

    public CartItem() {
    }

    public BigDecimal getUnitPrice() {
        return product.getBestBricksPrice();
    }

    public BigDecimal getOfficialUnitPrice() {
        return product.getOfficialPrice();
    }

    public BigDecimal getLineTotal() {
        return getUnitPrice().multiply(BigDecimal.valueOf(quantity)).setScale(2, RoundingMode.HALF_UP);
    }

    public BigDecimal getOfficialLineTotal() {
        return getOfficialUnitPrice().multiply(BigDecimal.valueOf(quantity)).setScale(2, RoundingMode.HALF_UP);
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getCartId() { return cartId != null ? cartId : (cart != null ? cart.getId() : null); }
    public void setCartId(Long cartId) { this.cartId = cartId; }

    public Cart getCart() { return cart; }
    public void setCart(Cart cart) {
        this.cart = cart;
        if (cart != null) {
            this.cartId = cart.getId();
        }
    }

    public Long getProductId() { return productId != null ? productId : (product != null ? product.getId() : null); }
    public void setProductId(Long productId) { this.productId = productId; }

    public Product getProduct() { return product; }
    public void setProduct(Product product) {
        this.product = product;
        if (product != null) {
            this.productId = product.getId();
        }
    }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
}
