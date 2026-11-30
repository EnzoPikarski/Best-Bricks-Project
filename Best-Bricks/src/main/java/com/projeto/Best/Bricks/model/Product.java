package com.projeto.Best.Bricks.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Product {

    public static final BigDecimal DISCOUNT_FACTOR = new BigDecimal("0.90");

    private Long id;
    private Long categoryId;
    private Category category;
    private String sku;
    private String name;
    private String slug;
    private String description;
    private Integer pieceCount;
    private String recommendedAge;
    private Integer minAge = 6;
    private BigDecimal officialPrice;
    private BigDecimal bestBricksPrice;
    private Integer stockQuantity = 0;
    private boolean featured = false;
    private boolean newRelease = false;
    private boolean onSale = true;
    private String sourceReference;
    private LocalDate sourceCheckedAt;
    private String dataStatus = "VERIFIED";
    private boolean active = true;
    private List<ProductImage> images = new ArrayList<>();

    public Product() {
    }

    public void recalculatePrices() {
        if (this.officialPrice != null) {
            this.officialPrice = this.officialPrice.setScale(2, RoundingMode.HALF_UP);
            this.bestBricksPrice = this.officialPrice
                    .multiply(DISCOUNT_FACTOR)
                    .setScale(2, RoundingMode.HALF_UP);
        }
    }

    public BigDecimal getDiscountAmount() {
        if (officialPrice == null || getBestBricksPrice() == null) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        return officialPrice.subtract(getBestBricksPrice()).setScale(2, RoundingMode.HALF_UP);
    }

    public boolean isInStock() {
        return stockQuantity != null && stockQuantity > 0;
    }

    public String getPrimaryImageUrl() {
        if (images != null && !images.isEmpty()) {
            return images.get(0).getImageUrl();
        }
        return "/images/placeholder-brick.svg";
    }

    public void addImage(String imageUrl, String altText, int sortOrder) {
        ProductImage img = new ProductImage();
        img.setProduct(this);
        img.setImageUrl(imageUrl);
        img.setAltText(altText);
        img.setSortOrder(sortOrder);
        this.images.add(img);
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getCategoryId() { return categoryId != null ? categoryId : (category != null ? category.getId() : null); }
    public void setCategoryId(Long categoryId) { this.categoryId = categoryId; }

    public Category getCategory() { return category; }
    public void setCategory(Category category) {
        this.category = category;
        if (category != null) {
            this.categoryId = category.getId();
        }
    }

    public String getSku() { return sku; }
    public void setSku(String sku) { this.sku = sku; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getSlug() { return slug; }
    public void setSlug(String slug) { this.slug = slug; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Integer getPieceCount() { return pieceCount; }
    public void setPieceCount(Integer pieceCount) { this.pieceCount = pieceCount; }

    public String getRecommendedAge() { return recommendedAge; }
    public void setRecommendedAge(String recommendedAge) { this.recommendedAge = recommendedAge; }

    public Integer getMinAge() { return minAge; }
    public void setMinAge(Integer minAge) { this.minAge = minAge; }

    public BigDecimal getOfficialPrice() { return officialPrice; }
    public void setOfficialPrice(BigDecimal officialPrice) {
        this.officialPrice = officialPrice;
        recalculatePrices();
    }

    public BigDecimal getBestBricksPrice() {
        if (bestBricksPrice == null && officialPrice != null) {
            recalculatePrices();
        }
        return bestBricksPrice;
    }

    public void setBestBricksPrice(BigDecimal bestBricksPrice) {
        this.bestBricksPrice = bestBricksPrice;
    }

    public Integer getStockQuantity() { return stockQuantity; }
    public void setStockQuantity(Integer stockQuantity) { this.stockQuantity = stockQuantity; }

    public boolean isFeatured() { return featured; }
    public void setFeatured(boolean featured) { this.featured = featured; }

    public boolean isNewRelease() { return newRelease; }
    public void setNewRelease(boolean newRelease) { this.newRelease = newRelease; }

    public boolean isOnSale() { return onSale; }
    public void setOnSale(boolean onSale) { this.onSale = onSale; }

    public String getSourceReference() { return sourceReference; }
    public void setSourceReference(String sourceReference) { this.sourceReference = sourceReference; }

    public LocalDate getSourceCheckedAt() { return sourceCheckedAt; }
    public void setSourceCheckedAt(LocalDate sourceCheckedAt) { this.sourceCheckedAt = sourceCheckedAt; }

    public String getDataStatus() { return dataStatus; }
    public void setDataStatus(String dataStatus) { this.dataStatus = dataStatus; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }

    public List<ProductImage> getImages() { return images; }
    public void setImages(List<ProductImage> images) { this.images = images; }
}
