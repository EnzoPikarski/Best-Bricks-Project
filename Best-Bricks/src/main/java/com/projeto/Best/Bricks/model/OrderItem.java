package com.projeto.Best.Bricks.model;

import java.math.BigDecimal;

public class OrderItem {

    private Long id;
    private Long orderId;
    private CustomerOrder order;
    private Long productId;
    private Product product;
    private String productNameSnapshot;
    private String skuSnapshot;
    private String imageUrlSnapshot;
    private BigDecimal officialUnitPriceSnapshot;
    private BigDecimal unitPriceSnapshot;
    private int quantity;
    private BigDecimal lineTotal;

    public OrderItem() {
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getOrderId() { return orderId != null ? orderId : (order != null ? order.getId() : null); }
    public void setOrderId(Long orderId) { this.orderId = orderId; }

    public CustomerOrder getOrder() { return order; }
    public void setOrder(CustomerOrder order) {
        this.order = order;
        if (order != null) {
            this.orderId = order.getId();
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

    public String getProductNameSnapshot() { return productNameSnapshot; }
    public void setProductNameSnapshot(String productNameSnapshot) { this.productNameSnapshot = productNameSnapshot; }

    public String getSkuSnapshot() { return skuSnapshot; }
    public void setSkuSnapshot(String skuSnapshot) { this.skuSnapshot = skuSnapshot; }

    public String getImageUrlSnapshot() { return imageUrlSnapshot; }
    public void setImageUrlSnapshot(String imageUrlSnapshot) { this.imageUrlSnapshot = imageUrlSnapshot; }

    public BigDecimal getOfficialUnitPriceSnapshot() { return officialUnitPriceSnapshot; }
    public void setOfficialUnitPriceSnapshot(BigDecimal officialUnitPriceSnapshot) { this.officialUnitPriceSnapshot = officialUnitPriceSnapshot; }

    public BigDecimal getUnitPriceSnapshot() { return unitPriceSnapshot; }
    public void setUnitPriceSnapshot(BigDecimal unitPriceSnapshot) { this.unitPriceSnapshot = unitPriceSnapshot; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public BigDecimal getLineTotal() { return lineTotal; }
    public void setLineTotal(BigDecimal lineTotal) { this.lineTotal = lineTotal; }
}
