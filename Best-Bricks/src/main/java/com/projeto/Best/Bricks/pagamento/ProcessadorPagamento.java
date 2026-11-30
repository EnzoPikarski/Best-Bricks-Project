package com.projeto.Best.Bricks.pagamento;

import com.projeto.Best.Bricks.dto.CheckoutForm;
import com.projeto.Best.Bricks.model.CustomerOrder;
import com.projeto.Best.Bricks.model.Payment;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Classe abstrata base para processadores de pagamento da Best Bricks.
 *
 * Conceitos de POO aplicados (Aulas 8 e 9):
 * - Abstracao: define a estrutura comum e delega o comportamento especifico as subclasses.
 * - Heranca: estendida por ProcessadorPagamentoPix e ProcessadorPagamentoCartao.
 * - Sobrecarga de metodos (Overload - referencia Aula 8, classe Foo):
 *   calcularValorParcela(BigDecimal) e calcularValorParcela(BigDecimal, int).
 */
public abstract class ProcessadorPagamento implements ValidavelPagamento {

    private final String nomeExibicao;

    protected ProcessadorPagamento(String nomeExibicao) {
        this.nomeExibicao = nomeExibicao;
    }

    public String getNomeExibicao() {
        return nomeExibicao;
    }

    /**
     * Metodo abstrato sobrescrito (@Override) por cada subclasse concreta
     * para processar o pagamento de forma polimorfica.
     */
    public abstract Payment processarPagamento(CustomerOrder order, CheckoutForm form);

    /**
     * Sobrecarga 1: calcula o valor para pagamento a vista (1 parcela).
     */
    public BigDecimal calcularValorParcela(BigDecimal valorTotal) {
        return calcularValorParcela(valorTotal, 1);
    }

    /**
     * Sobrecarga 2: calcula o valor de cada parcela para pagamentos parcelados.
     */
    public BigDecimal calcularValorParcela(BigDecimal valorTotal, int parcelas) {
        if (valorTotal == null) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        int qtdParcelas = Math.max(1, parcelas);
        return valorTotal.divide(BigDecimal.valueOf(qtdParcelas), 2, RoundingMode.HALF_UP);
    }

    /**
     * Metodo concreto passivel de sobrescrita (@Override) pelas subclasses.
     */
    public String gerarResumoOperacao(Payment payment) {
        return nomeExibicao + " - R$ " + payment.getAmount().setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Metodo auxiliar reutilizado pelas subclasses para inicializar atributos comuns.
     */
    protected Payment criarPagamentoBase(CustomerOrder order) {
        Payment payment = new Payment();
        payment.setOrder(order);
        payment.setMethod(getMetodoSuportado());
        payment.setAmount(order.getTotalAmount());
        payment.setSimulatedMode(true);
        return payment;
    }
}
