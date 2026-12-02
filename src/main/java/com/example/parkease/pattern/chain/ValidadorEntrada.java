package com.example.parkease.pattern.chain;

public abstract class ValidadorEntrada {

    private ValidadorEntrada proximo;

    public ValidadorEntrada definirProximo(ValidadorEntrada proximo) {
        this.proximo = proximo;
        return proximo;
    }

    public void validar(PedidoEntrada pedido) {
        executar(pedido);
        if (proximo != null) {
            proximo.validar(pedido);
        }
    }

    protected abstract void executar(PedidoEntrada pedido);
}