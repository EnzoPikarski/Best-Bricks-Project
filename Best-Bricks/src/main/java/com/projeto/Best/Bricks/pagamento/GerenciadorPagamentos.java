package com.projeto.Best.Bricks.pagamento;

import com.projeto.Best.Bricks.dto.CheckoutForm;
import com.projeto.Best.Bricks.exception.InvalidOperationException;
import com.projeto.Best.Bricks.model.CustomerOrder;
import com.projeto.Best.Bricks.model.Payment;
import com.projeto.Best.Bricks.model.PaymentMethod;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Gerenciador polimorfico de processadores de pagamento.
 *
 * Conceito de POO (Aula 9 - referencia PetShop com ArrayList<Animal>):
 * Mantem um ArrayList tipado pela classe-base ProcessadorPagamento e executa
 * validacao e processamento de forma polimorfica sem acoplar o OrderService
 * a blocos condicionais if/else por tipo de pagamento.
 */
@Component
public class GerenciadorPagamentos {

    private final ArrayList<ProcessadorPagamento> processadores;

    public GerenciadorPagamentos(List<ProcessadorPagamento> processadoresDisponiveis) {
        this.processadores = new ArrayList<>(processadoresDisponiveis);
    }

    public List<ProcessadorPagamento> listarProcessadores() {
        return Collections.unmodifiableList(processadores);
    }

    /**
     * Localiza o processador adequado percorrendo a lista polimorfica pela referencia da classe-base.
     */
    public ProcessadorPagamento selecionarProcessador(PaymentMethod metodo) {
        for (ProcessadorPagamento processador : processadores) {
            if (processador.suporta(metodo)) {
                return processador;
            }
        }
        throw new InvalidOperationException("Forma de pagamento não suportada: " + metodo);
    }

    /**
     * Executa o processamento de pagamento polimorficamente atraves da referencia ProcessadorPagamento.
     */
    public Payment executarProcessamento(CustomerOrder order, CheckoutForm form) {
        ProcessadorPagamento processador = selecionarProcessador(form.getPaymentMethod());
        return processador.processarPagamento(order, form);
    }

    /**
     * Valida os dados de checkout polimorficamente antes de gerar o pedido.
     */
    public void validarCheckout(CheckoutForm form) {
        ProcessadorPagamento processador = selecionarProcessador(form.getPaymentMethod());
        processador.validar(form);
    }
}
