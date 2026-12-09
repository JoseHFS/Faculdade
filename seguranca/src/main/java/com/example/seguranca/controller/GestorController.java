package com.example.seguranca.controller;

import com.example.seguranca.dto.UsuarioResponse;
import com.example.seguranca.model.Usuario;
import com.example.seguranca.service.UsuarioService;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/gestor")
public class GestorController {

    private final UsuarioService usuarioService;

    public GestorController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping("/usuarios")
    public List<UsuarioResponse> listarUsuarios() {

        return usuarioService.listarTodos()
                .stream()
                .map(this::converter)
                .toList();
    }

    @PutMapping("/usuarios/{id}/status")
    public UsuarioResponse alterarStatus(
            @PathVariable Long id,
            @RequestBody AlterarStatusRequest dados) {

        Usuario usuario = usuarioService.alterarStatus(
                id, dados.ativo()
        );

        return converter(usuario);
    }

    private UsuarioResponse converter(Usuario usuario) {
        return new UsuarioResponse(
                usuario.getId(),
                usuario.getNome(),
                usuario.getEmail(),
                usuario.getPerfil(),
                usuario.isAtivo()
        );
    }

    public record AlterarStatusRequest(boolean ativo) {
    }
}

