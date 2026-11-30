package com.projeto.Best.Bricks.dto;

import java.math.BigDecimal;

public class CatalogFilter {
    private String q;
    private String category;
    private BigDecimal minPrice;
    private BigDecimal maxPrice;
    private boolean availableOnly;
    private String ageRange;
    private String sort = "relevance";

    public String getQ() { return q; }
    public void setQ(String q) { this.q = q; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public BigDecimal getMinPrice() { return minPrice; }
    public void setMinPrice(BigDecimal minPrice) { this.minPrice = minPrice; }

    public BigDecimal getMaxPrice() { return maxPrice; }
    public void setMaxPrice(BigDecimal maxPrice) { this.maxPrice = maxPrice; }

    public boolean isAvailableOnly() { return availableOnly; }
    public void setAvailableOnly(boolean availableOnly) { this.availableOnly = availableOnly; }

    public String getAgeRange() { return ageRange; }
    public void setAgeRange(String ageRange) { this.ageRange = ageRange; }

    public String getSort() { return sort; }
    public void setSort(String sort) { this.sort = sort; }
}
