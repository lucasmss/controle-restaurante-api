package br.com.lucas.controlerestauranteapi.dto;

public record LoginRequest(
        String email,
        String senha
) {
}