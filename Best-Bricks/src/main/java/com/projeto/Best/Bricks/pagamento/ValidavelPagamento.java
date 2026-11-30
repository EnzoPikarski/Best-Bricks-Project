package com.projeto.Best.Bricks.pagamento;

import com.projeto.Best.Bricks.dto.CheckoutForm;
import com.projeto.Best.Bricks.model.PaymentMethod;

/**
 * Interface de contrato para validacao de meios de pagamento.
 * Conceito de POO (Aula 9): uso de interface e metodo default.
 */
public interface ValidavelPagamento {

    /**
     * Valida os dados informados no formulario de checkout antes de processar o pagamento.
     */
    void validar(CheckoutForm form);

    /**
     * Retorna o metodo de pagamento atendido pela implementacao.
     */
    PaymentMethod getMetodoSuportado();

    /**
     * Metodo concreto default em interface (referencia: Aula 9 - Brincavel).
     * Verifica se esta implementacao atende ao metodo solicitado.
     */
    default boolean suporta(PaymentMethod metodo) {
        return getMetodoSuportado() == metodo;
    }
}
