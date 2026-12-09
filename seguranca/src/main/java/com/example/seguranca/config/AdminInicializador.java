package com.example.seguranca.config;

import com.example.seguranca.model.Usuario;
import com.example.seguranca.model.Perfil;
import com.example.seguranca.repository.UsuarioRepository;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class AdminInicializador {

    @Bean
    public CommandLineRunner criarAdmin(
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder) {

        return args -> {

            String email = "admin@email.com";

            if (!usuarioRepository.existsByEmail(email)) {

                Usuario admin = new Usuario();

                admin.setNome("Administrador");
                admin.setEmail(email);
                admin.setSenha(passwordEncoder.encode("Admin@123"));
                admin.setPerfil(Perfil.ADMIN);
                admin.setAtivo(true);

                usuarioRepository.save(admin);

                System.out.println("Administrador inicial criado!");
            }
        };
    }
}

