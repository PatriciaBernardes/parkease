package com.example.parkease.pattern.chain;

import java.util.regex.Pattern;

import org.springframework.stereotype.Component;

import com.example.parkease.exception.RegraNegocioException;

@Component
public class ValidadorPlaca extends ValidadorEntrada {

    // aceita ABC1234 (padrão antigo) e ABC1D23 (Mercosul)
    private static final Pattern PLACA = Pattern.compile("^[A-Z]{3}[0-9][A-Z0-9][0-9]{2}$");

    @Override
    protected void executar(PedidoEntrada pedido) {
        String placa = pedido.placa() == null ? "" : pedido.placa().trim().toUpperCase();
        if (!PLACA.matcher(placa).matches()) {
            throw new RegraNegocioException("Placa inválida. Use ABC1234 ou ABC1D23.");
        }
    }
}