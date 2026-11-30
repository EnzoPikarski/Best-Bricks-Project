package com.projeto.Best.Bricks.dto;

import com.projeto.Best.Bricks.model.PaymentMethod;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public class CheckoutForm {

    @NotNull(message = "Selecione um endereço de entrega.")
    private Long addressId;

    @NotNull(message = "Escolha uma forma de pagamento.")
    private PaymentMethod paymentMethod = PaymentMethod.PIX;

    @Min(1)
    @Max(12)
    private int installments = 1;

    // Campos usados somente para validacao/demonstracao de cartao (nunca persistidos por completo)
    private String cardHolderName;
    private String cardNumber;
    private String cardExpiry;
    private String cardCvv;

    public Long getAddressId() { return addressId; }
    public void setAddressId(Long addressId) { this.addressId = addressId; }

    public PaymentMethod getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(PaymentMethod paymentMethod) { this.paymentMethod = paymentMethod; }

    public int getInstallments() { return installments; }
    public void setInstallments(int installments) { this.installments = installments; }

    public String getCardHolderName() { return cardHolderName; }
    public void setCardHolderName(String cardHolderName) { this.cardHolderName = cardHolderName; }

    public String getCardNumber() { return cardNumber; }
    public void setCardNumber(String cardNumber) { this.cardNumber = cardNumber; }

    public String getCardExpiry() { return cardExpiry; }
    public void setCardExpiry(String cardExpiry) { this.cardExpiry = cardExpiry; }

    public String getCardCvv() { return cardCvv; }
    public void setCardCvv(String cardCvv) { this.cardCvv = cardCvv; }
}
