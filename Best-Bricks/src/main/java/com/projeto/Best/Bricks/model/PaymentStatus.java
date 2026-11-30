package com.projeto.Best.Bricks.model;

public enum PaymentStatus {
    PENDING("Aguardando pagamento"),
    SIMULATED_APPROVED("Pagamento confirmado"),
    FAILED("Pagamento recusado"),
    CANCELLED("Cancelado");

    private final String label;

    PaymentStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
