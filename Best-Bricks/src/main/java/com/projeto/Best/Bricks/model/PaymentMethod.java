package com.projeto.Best.Bricks.model;

public enum PaymentMethod {
    PIX("PIX"),
    CREDIT_CARD("Cartão de Crédito");

    private final String label;

    PaymentMethod(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
