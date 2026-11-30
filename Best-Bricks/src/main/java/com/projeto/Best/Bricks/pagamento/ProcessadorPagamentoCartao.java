package com.projeto.Best.Bricks.pagamento;

import com.projeto.Best.Bricks.dto.CheckoutForm;
import com.projeto.Best.Bricks.exception.InvalidOperationException;
import com.projeto.Best.Bricks.model.CustomerOrder;
import com.projeto.Best.Bricks.model.OrderStatus;
import com.projeto.Best.Bricks.model.Payment;
import com.projeto.Best.Bricks.model.PaymentMethod;
import com.projeto.Best.Bricks.model.PaymentStatus;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Implementacao concreta para pagamentos demonstrativos via Cartao de Credito.
 * Conceitos de POO (Aulas 8 e 9): Heranca (extends), Sobrescrita (@Override)
 * e uso da sobrecarga de calcularValorParcela(total, parcelas).
 *
 * Seguranca: nunca armazena CVV ou numero completo do cartao (apenas bandeira e 4 ultimos digitos).
 */
@Component
public class ProcessadorPagamentoCartao extends ProcessadorPagamento {

    public ProcessadorPagamentoCartao() {
        super("Cartão de Crédito");
    }

    @Override
    public PaymentMethod getMetodoSuportado() {
        return PaymentMethod.CREDIT_CARD;
    }

    @Override
    public void validar(CheckoutForm form) {
        if (form == null || form.getPaymentMethod() != PaymentMethod.CREDIT_CARD) {
            throw new InvalidOperationException("Método de pagamento incompatível com o processador de cartão.");
        }
        if (form.getCardHolderName() == null || form.getCardHolderName().trim().length() < 3) {
            throw new InvalidOperationException("Informe o nome do titular do cartão.");
        }
        String digits = form.getCardNumber() != null ? form.getCardNumber().replaceAll("\\D", "") : "";
        if (digits.length() < 13 || digits.length() > 19) {
            throw new InvalidOperationException("Número de cartão inválido (informe entre 13 e 19 dígitos).");
        }
        if (form.getCardExpiry() == null || !form.getCardExpiry().trim().matches("^(0[1-9]|1[0-2])/(\\d{2}|\\d{4})$")) {
            throw new InvalidOperationException("Validade do cartão inválida. Use o formato MM/AA.");
        }
        String cvv = form.getCardCvv() != null ? form.getCardCvv().replaceAll("\\D", "") : "";
        if (cvv.length() < 3 || cvv.length() > 4) {
            throw new InvalidOperationException("Código de segurança (CVV) inválido.");
        }
    }

    @Override
    public Payment processarPagamento(CustomerOrder order, CheckoutForm form) {
        validar(form);

        String digits = form.getCardNumber().replaceAll("\\D", "");
        int parcelas = Math.max(1, Math.min(12, form.getInstallments()));

        Payment payment = criarPagamentoBase(order);
        order.setStatus(OrderStatus.PAID);
        payment.setStatus(PaymentStatus.SIMULATED_APPROVED);
        payment.setInstallments(parcelas);
        payment.setCardHolderName(form.getCardHolderName().trim().toUpperCase());
        payment.setCardBrand(detectarBandeira(digits));
        payment.setCardLast4(digits.substring(digits.length() - 4));
        payment.setPaidAt(LocalDateTime.now());
        payment.setDisclaimer(null);
        return payment;
    }

    @Override
    public String gerarResumoOperacao(Payment payment) {
        BigDecimal valorParcela = calcularValorParcela(payment.getAmount(), payment.getInstallments());
        return payment.getCardBrand() + " final " + payment.getCardLast4()
                + " em " + payment.getInstallments() + "x de R$ " + valorParcela;
    }

    private String detectarBandeira(String digits) {
        if (digits.startsWith("4")) return "Visa";
        if (digits.startsWith("5")) return "Mastercard";
        if (digits.startsWith("34") || digits.startsWith("37")) return "Amex";
        if (digits.startsWith("6")) return "Elo";
        return "Cartão";
    }
}
