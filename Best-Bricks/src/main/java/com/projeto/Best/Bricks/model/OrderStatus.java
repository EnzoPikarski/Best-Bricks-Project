package com.projeto.Best.Bricks.model;

public enum OrderStatus {
    PENDING_PAYMENT("Aguardando pagamento"),
    PAID("Pagamento confirmado"),
    PREPARING("Em separação"),
    SHIPPED("Enviado"),
    DELIVERED("Entregue"),
    CANCELLED("Cancelado");

    private final String label;

    OrderStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
