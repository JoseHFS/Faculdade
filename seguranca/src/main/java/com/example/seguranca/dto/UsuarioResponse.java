package com.example.seguranca.dto;

import com.example.seguranca.model.Perfil;

public record UsuarioResponse(
        Long id,
        String nome,
        String email,
        Perfil perfil,
        boolean ativo
) {
}
