package com.projeto.Best.Bricks.pagamento;

import com.projeto.Best.Bricks.dto.CheckoutForm;
import com.projeto.Best.Bricks.exception.InvalidOperationException;
import com.projeto.Best.Bricks.model.CustomerOrder;
import com.projeto.Best.Bricks.model.OrderStatus;
import com.projeto.Best.Bricks.model.Payment;
import com.projeto.Best.Bricks.model.PaymentMethod;
import com.projeto.Best.Bricks.model.PaymentStatus;
import com.projeto.Best.Bricks.service.PixQrService;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ProcessadorPagamentoPooTest {

    private final PixQrService pixQrService = new PixQrService();
    private final ProcessadorPagamentoPix pix = new ProcessadorPagamentoPix(pixQrService);
    private final ProcessadorPagamentoCartao cartao = new ProcessadorPagamentoCartao();
    private final GerenciadorPagamentos gerenciador = new GerenciadorPagamentos(List.of(pix, cartao));

    @Test
    void deveDemonstrarHerancaInterfacePolimorfismoESobrecarga() {
        // Polimorfismo: referencias da classe-base ProcessadorPagamento e interface ValidavelPagamento
        ProcessadorPagamento procPix = gerenciador.selecionarProcessador(PaymentMethod.PIX);
        ProcessadorPagamento procCartao = gerenciador.selecionarProcessador(PaymentMethod.CREDIT_CARD);

        assertThat(procPix).isInstanceOf(ProcessadorPagamentoPix.class);
        assertThat(procPix).isInstanceOf(ValidavelPagamento.class);
        assertThat(procPix.suporta(PaymentMethod.PIX)).isTrue();
        assertThat(procPix.suporta(PaymentMethod.CREDIT_CARD)).isFalse();

        assertThat(procCartao).isInstanceOf(ProcessadorPagamentoCartao.class);
        assertThat(procCartao.suporta(PaymentMethod.CREDIT_CARD)).isTrue();

        // Sobrecarga de metodos (Aula 8)
        BigDecimal total = new BigDecimal("600.00");
        assertThat(procCartao.calcularValorParcela(total)).isEqualByComparingTo("600.00");
        assertThat(procCartao.calcularValorParcela(total, 6)).isEqualByComparingTo("100.00");
    }

    @Test
    void deveProcessarPixPolimorficamente() {
        CustomerOrder order = new CustomerOrder();
        order.setOrderNumber("BB-20261130-PIX001");
        order.setTotalAmount(new BigDecimal("450.00"));

        CheckoutForm form = new CheckoutForm();
        form.setPaymentMethod(PaymentMethod.PIX);
        form.setInstallments(1);

        Payment payment = gerenciador.executarProcessamento(order, form);
        order.setPayment(payment);

        assertThat(order.getStatus()).isEqualTo(OrderStatus.PENDING_PAYMENT);
        assertThat(payment.getStatus()).isEqualTo(PaymentStatus.PENDING);
        assertThat(payment.getPixCopyPasteCode()).contains("BEST BRICKS");
        assertThat(pix.gerarResumoOperacao(payment)).contains("PIX à vista");

        pix.confirmarPagamentoSimulado(order);
        assertThat(order.getStatus()).isEqualTo(OrderStatus.PAID);
        assertThat(payment.getStatus()).isEqualTo(PaymentStatus.SIMULATED_APPROVED);
        assertThat(payment.getPaidAt()).isNotNull();
    }

    @Test
    void deveProcessarCartaoPolimorficamenteSemArmazenarDadosSensiveis() {
        CustomerOrder order = new CustomerOrder();
        order.setOrderNumber("BB-20261130-CRD001");
        order.setTotalAmount(new BigDecimal("900.00"));

        CheckoutForm form = new CheckoutForm();
        form.setPaymentMethod(PaymentMethod.CREDIT_CARD);
        form.setInstallments(3);
        form.setCardHolderName("Maria Construtora");
        form.setCardNumber("4532 1111 2222 9876");
        form.setCardExpiry("12/29");
        form.setCardCvv("123");

        Payment payment = gerenciador.executarProcessamento(order, form);

        assertThat(order.getStatus()).isEqualTo(OrderStatus.PAID);
        assertThat(payment.getStatus()).isEqualTo(PaymentStatus.SIMULATED_APPROVED);
        assertThat(payment.getCardBrand()).isEqualTo("Visa");
        assertThat(payment.getCardLast4()).isEqualTo("9876");
        assertThat(payment.getInstallments()).isEqualTo(3);
        assertThat(cartao.gerarResumoOperacao(payment)).contains("Visa final 9876").contains("3x de R$ 300.00");
    }

    @Test
    void deveRejeitarCartaoInvalidoNaValidacaoPolimorfica() {
        CheckoutForm form = new CheckoutForm();
        form.setPaymentMethod(PaymentMethod.CREDIT_CARD);
        form.setCardHolderName("AB");
        form.setCardNumber("123");
        form.setCardExpiry("99/99");
        form.setCardCvv("1");

        assertThatThrownBy(() -> gerenciador.validarCheckout(form))
                .isInstanceOf(InvalidOperationException.class);
    }
}
