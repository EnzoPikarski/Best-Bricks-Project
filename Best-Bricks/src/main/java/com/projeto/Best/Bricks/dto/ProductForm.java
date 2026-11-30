package com.projeto.Best.Bricks.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public class ProductForm {

    private Long id;

    @NotNull(message = "Selecione a linha LEGO.")
    private Long categoryId;

    @NotBlank(message = "Informe o SKU.")
    @Size(max = 40)
    private String sku;

    @NotBlank(message = "Informe o nome oficial.")
    @Size(max = 160)
    private String name;

    @NotBlank(message = "Informe a descrição.")
    private String description;

    @NotNull(message = "Informe o número de peças.")
    @Min(value = 1, message = "O número de peças deve ser maior que zero.")
    private Integer pieceCount;

    @NotBlank(message = "Informe a idade recomendada (ex.: 9+).")
    @Size(max = 20)
    private String recommendedAge;

    @NotNull(message = "Informe a idade mínima numérica.")
    @Min(1)
    private Integer minAge = 6;

    @NotNull(message = "Informe o preço oficial de referência.")
    @DecimalMin(value = "1.00", message = "O preço deve ser positivo.")
    private BigDecimal officialPrice;

    @NotNull(message = "Informe o estoque.")
    @Min(value = 0, message = "Estoque não pode ser negativo.")
    private Integer stockQuantity = 10;

    private boolean featured;
    private boolean newRelease;
    private boolean onSale = true;
    private boolean active = true;

    @Size(max = 300)
    private String sourceReference;

    @NotBlank
    private String dataStatus = "VERIFIED";

    // Uma URL por linha para galeria multi-angulo
    private String imageUrlsText;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getCategoryId() { return categoryId; }
    public void setCategoryId(Long categoryId) { this.categoryId = categoryId; }

    public String getSku() { return sku; }
    public void setSku(String sku) { this.sku = sku; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Integer getPieceCount() { return pieceCount; }
    public void setPieceCount(Integer pieceCount) { this.pieceCount = pieceCount; }

    public String getRecommendedAge() { return recommendedAge; }
    public void setRecommendedAge(String recommendedAge) { this.recommendedAge = recommendedAge; }

    public Integer getMinAge() { return minAge; }
    public void setMinAge(Integer minAge) { this.minAge = minAge; }

    public BigDecimal getOfficialPrice() { return officialPrice; }
    public void setOfficialPrice(BigDecimal officialPrice) { this.officialPrice = officialPrice; }

    public Integer getStockQuantity() { return stockQuantity; }
    public void setStockQuantity(Integer stockQuantity) { this.stockQuantity = stockQuantity; }

    public boolean isFeatured() { return featured; }
    public void setFeatured(boolean featured) { this.featured = featured; }

    public boolean isNewRelease() { return newRelease; }
    public void setNewRelease(boolean newRelease) { this.newRelease = newRelease; }

    public boolean isOnSale() { return onSale; }
    public void setOnSale(boolean onSale) { this.onSale = onSale; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }

    public String getSourceReference() { return sourceReference; }
    public void setSourceReference(String sourceReference) { this.sourceReference = sourceReference; }

    public String getDataStatus() { return dataStatus; }
    public void setDataStatus(String dataStatus) { this.dataStatus = dataStatus; }

    public String getImageUrlsText() { return imageUrlsText; }
    public void setImageUrlsText(String imageUrlsText) { this.imageUrlsText = imageUrlsText; }
}
