package com.projeto.Best.Bricks.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Payment {

    private Long id;
    private Long orderId;
    private CustomerOrder order;
    private PaymentMethod method;
    private PaymentStatus status = PaymentStatus.PENDING;
    private BigDecimal amount;
    private int installments = 1;
    private String pixCopyPasteCode;
    private String cardHolderName;
    private String cardBrand;
    private String cardLast4;
    private boolean simulatedMode = true;
    private String disclaimer;
    private LocalDateTime createdAt;
    private LocalDateTime paidAt;

    public Payment() {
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

    public PaymentMethod getMethod() { return method; }
    public void setMethod(PaymentMethod method) { this.method = method; }

    public PaymentStatus getStatus() { return status; }
    public void setStatus(PaymentStatus status) { this.status = status; }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }

    public int getInstallments() { return installments; }
    public void setInstallments(int installments) { this.installments = installments; }

    public String getPixCopyPasteCode() { return pixCopyPasteCode; }
    public void setPixCopyPasteCode(String pixCopyPasteCode) { this.pixCopyPasteCode = pixCopyPasteCode; }

    public String getCardHolderName() { return cardHolderName; }
    public void setCardHolderName(String cardHolderName) { this.cardHolderName = cardHolderName; }

    public String getCardBrand() { return cardBrand; }
    public void setCardBrand(String cardBrand) { this.cardBrand = cardBrand; }

    public String getCardLast4() { return cardLast4; }
    public void setCardLast4(String cardLast4) { this.cardLast4 = cardLast4; }

    public boolean isSimulatedMode() { return simulatedMode; }
    public void setSimulatedMode(boolean simulatedMode) { this.simulatedMode = simulatedMode; }

    public String getDisclaimer() { return disclaimer; }
    public void setDisclaimer(String disclaimer) { this.disclaimer = disclaimer; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getPaidAt() { return paidAt; }
    public void setPaidAt(LocalDateTime paidAt) { this.paidAt = paidAt; }
}
