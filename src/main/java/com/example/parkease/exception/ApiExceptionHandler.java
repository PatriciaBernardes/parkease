package com.example.parkease.exception;

import java.util.HashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class ApiExceptionHandler {

    //RegraNegocioException → as validações da corrente e a falta de tarifa caem aqui.
    @ExceptionHandler(RegraNegocioException.class)
    public ResponseEntity<Map<String, Object>> regraNegocio(RegraNegocioException ex) {
        return resposta(HttpStatus.BAD_REQUEST, ex.getMessage());
    }

    //EntidadeNaoEncontradaException → quando não encontra vaga ou ticket, cai aqui.
    @ExceptionHandler(EntidadeNaoEncontradaException.class)
    public ResponseEntity<Map<String, Object>> naoEncontrado(EntidadeNaoEncontradaException ex) {
        return resposta(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    //MethodArgumentNotValidException → dispara quando o @Valid do DTO reprova (placa nula, tipo de veículo ausente). Ele pega a primeira mensagem de erro de campo e devolve algo como "placa: a placa é obrigatória"
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> validacao(MethodArgumentNotValidException ex) {
        String mensagem = ex.getBindingResult().getFieldErrors().stream()
                .map(erro -> erro.getField() + ": " + erro.getDefaultMessage())
                .findFirst()
                .orElse("Dados inválidos");
        return resposta(HttpStatus.BAD_REQUEST, mensagem);
    }

    //HttpMessageNotReadableException → acontece quando o JSON chega malformado ou com um valor de enum inexistente, tipo "tipoVeiculo": "CAMINHAO"
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, Object>> jsonInvalido(HttpMessageNotReadableException ex) {
        return resposta(HttpStatus.BAD_REQUEST,
                "JSON inválido. Verifique os nomes dos campos e use os enums em MAIÚSCULO "
                        + "(CARRO, MOTO, HORA, DIARIA, MENSALISTA).");
    }

    private ResponseEntity<Map<String, Object>> resposta(HttpStatus status, String mensagem) {
        Map<String, Object> corpo = new HashMap<>();
        corpo.put("status", status.value());
        corpo.put("erro", mensagem);
        return ResponseEntity.status(status).body(corpo);
    }
}