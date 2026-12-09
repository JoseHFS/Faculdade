package com.example.seguranca.controller;

import com.example.seguranca.dto.UsuarioResponse;
import com.example.seguranca.model.Perfil;
import com.example.seguranca.model.Usuario;
import com.example.seguranca.service.UsuarioService;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final UsuarioService usuarioService;

    public AdminController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @PutMapping("/usuarios/{id}/perfil")
    public UsuarioResponse alterarPerfil(
            @PathVariable Long id,
            @RequestBody AlterarPerfilRequest dados) {

        Usuario usuario = usuarioService.alterarPerfil(
                id, dados.perfil()
        );

        return converter(usuario);
    }

    @GetMapping("/relatorios")
    public RelatorioResponse relatorio() {

        List<Usuario> usuarios = usuarioService.listarTodos();

        long total = usuarios.size();

        long administradores = usuarios.stream()
                .filter(u -> u.getPerfil() == Perfil.ADMIN)
                .count();

        long gestores = usuarios.stream()
                .filter(u -> u.getPerfil() == Perfil.GESTOR)
                .count();

        long comuns = usuarios.stream()
                .filter(u -> u.getPerfil() == Perfil.USUARIO)
                .count();

        long ativos = usuarios.stream()
                .filter(Usuario::isAtivo)
                .count();

        long inativos = total - ativos;

        return new RelatorioResponse(
                total,
                administradores,
                gestores,
                comuns,
                ativos,
                inativos
        );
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

    public record AlterarPerfilRequest(Perfil perfil) {}

    public record RelatorioResponse(
            long totalUsuarios,
            long administradores,
            long gestores,
            long usuariosComuns,
            long ativos,
            long inativos
    ) {}
}

