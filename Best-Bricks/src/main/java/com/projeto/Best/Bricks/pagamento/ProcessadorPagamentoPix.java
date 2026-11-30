package com.projeto.Best.Bricks.pagamento;

import com.projeto.Best.Bricks.dto.CheckoutForm;
import com.projeto.Best.Bricks.exception.InvalidOperationException;
import com.projeto.Best.Bricks.model.CustomerOrder;
import com.projeto.Best.Bricks.model.OrderStatus;
import com.projeto.Best.Bricks.model.Payment;
import com.projeto.Best.Bricks.model.PaymentMethod;
import com.projeto.Best.Bricks.model.PaymentStatus;
import com.projeto.Best.Bricks.service.PixQrService;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Implementacao concreta para pagamentos demonstrativos via PIX.
 * Conceitos de POO (Aulas 8 e 9): Heranca (extends) e Sobrescrita (@Override).
 */
@Component
public class ProcessadorPagamentoPix extends ProcessadorPagamento {

    private final PixQrService pixQrService;

    public ProcessadorPagamentoPix(PixQrService pixQrService) {
        super("PIX");
        this.pixQrService = pixQrService;
    }

    @Override
    public PaymentMethod getMetodoSuportado() {
        return PaymentMethod.PIX;
    }

    @Override
    public void validar(CheckoutForm form) {
        if (form == null || form.getPaymentMethod() != PaymentMethod.PIX) {
            throw new InvalidOperationException("Método de pagamento incompatível com o processador PIX.");
        }
    }

    @Override
    public Payment processarPagamento(CustomerOrder order, CheckoutForm form) {
        validar(form);

        Payment payment = criarPagamentoBase(order);
        order.setStatus(OrderStatus.PENDING_PAYMENT);
        payment.setStatus(PaymentStatus.PENDING);
        payment.setInstallments(1);
        payment.setPixCopyPasteCode(
                pixQrService.buildDemonstrativePixPayload(order.getOrderNumber(), order.getTotalAmount())
        );
        payment.setDisclaimer(null);
        return payment;
    }

    /**
     * Simula a confirmacao de um pagamento PIX pendente.
     */
    public void confirmarPagamentoSimulado(CustomerOrder order) {
        Payment payment = order.getPayment();
        if (payment == null || payment.getMethod() != PaymentMethod.PIX) {
            throw new InvalidOperationException("Este pedido não utiliza pagamento via PIX.");
        }
        if (payment.getStatus() != PaymentStatus.SIMULATED_APPROVED) {
            payment.setStatus(PaymentStatus.SIMULATED_APPROVED);
            payment.setPaidAt(LocalDateTime.now());
            order.setStatus(OrderStatus.PAID);
        }
    }

    @Override
    public String gerarResumoOperacao(Payment payment) {
        BigDecimal valorAVista = calcularValorParcela(payment.getAmount());
        return "PIX à vista (demonstrativo) - R$ " + valorAVista + " [" + payment.getStatus().getLabel() + "]";
    }
}
