package com.projeto.Best.Bricks.model;

public class ProductImage {

    private Long id;
    private Long productId;
    private Product product;
    private String imageUrl;
    private String altText;
    private int sortOrder = 0;

    public ProductImage() {
    }

    public ProductImage(String imageUrl, String altText, int sortOrder) {
        this.imageUrl = imageUrl;
        this.altText = altText;
        this.sortOrder = sortOrder;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getProductId() { return productId != null ? productId : (product != null ? product.getId() : null); }
    public void setProductId(Long productId) { this.productId = productId; }

    public Product getProduct() { return product; }
    public void setProduct(Product product) {
        this.product = product;
        if (product != null) {
            this.productId = product.getId();
        }
    }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public String getAltText() { return altText; }
    public void setAltText(String altText) { this.altText = altText; }

    public int getSortOrder() { return sortOrder; }
    public void setSortOrder(int sortOrder) { this.sortOrder = sortOrder; }
}
