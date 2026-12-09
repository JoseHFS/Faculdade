package com.example.seguranca.controller;

import com.example.seguranca.model.Usuario;
import com.example.seguranca.repository.UsuarioRepository;
import com.example.seguranca.security.JwtService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthController(
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService) {

        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(
            @RequestBody LoginRequest dados) {

        Usuario usuario = usuarioRepository
                .findByEmail(dados.email())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Email ou senha inválidos"
                ));

        if (!passwordEncoder.matches(
                dados.senha(), usuario.getSenha())
                || !usuario.isAtivo()) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Email ou senha inválidos"
            );
        }

        String token = jwtService.gerarToken(usuario.getEmail());

        return ResponseEntity.ok(
                new LoginResponse(token, "Bearer")
        );
    }

    public record LoginRequest(String email, String senha) {
    }

    public record LoginResponse(String token, String tipo) {
    }
}

