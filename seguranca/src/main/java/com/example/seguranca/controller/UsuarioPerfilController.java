package com.example.seguranca.controller;

import com.example.seguranca.dto.UsuarioResponse;
import com.example.seguranca.model.Usuario;
import com.example.seguranca.service.UsuarioService;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/usuario/me")
public class UsuarioPerfilController {

    private final UsuarioService usuarioService;

    public UsuarioPerfilController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping
    public UsuarioResponse meusDados(Authentication autenticacao) {

        Usuario usuario = usuarioService.buscarPorEmail(
                autenticacao.getName()
        );

        return converter(usuario);
    }

    @PutMapping
    public UsuarioResponse atualizarDados(
            Authentication autenticacao,
            @RequestBody AtualizarDadosRequest dados) {

        Usuario usuario = usuarioService.atualizarProprioPerfil(
                autenticacao.getName(),
                dados.nome(),
                dados.email()
        );

        return converter(usuario);
    }

    @PutMapping("/senha")
    public String alterarSenha(
            Authentication autenticacao,
            @RequestBody AlterarSenhaRequest dados) {

        usuarioService.alterarPropriaSenha(
                autenticacao.getName(),
                dados.senhaAtual(),
                dados.novaSenha()
        );

        return "Senha alterada com sucesso!";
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

    public record AtualizarDadosRequest(
            String nome,
            String email
    ) {}

    public record AlterarSenhaRequest(
            String senhaAtual,
            String novaSenha
    ) {}
}
