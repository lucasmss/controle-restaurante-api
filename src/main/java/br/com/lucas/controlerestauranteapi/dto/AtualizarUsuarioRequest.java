package br.com.lucas.controlerestauranteapi.dto;

import br.com.lucas.controlerestauranteapi.enums.Role;

public record AtualizarUsuarioRequest(
        String nome,
        String email,
        String senha,
        Role role,
        Boolean ativo
) {
}