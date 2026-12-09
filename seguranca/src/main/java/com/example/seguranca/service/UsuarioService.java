
package com.example.seguranca.service;

import com.example.seguranca.model.Perfil;
import com.example.seguranca.model.Usuario;
import com.example.seguranca.repository.UsuarioRepository;

import org.springframework.stereotype.Service;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(UsuarioRepository usuarioRepository,
                          PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

public Usuario cadastrar(Usuario usuario) {

    if (usuario.getNome() == null || usuario.getNome().isBlank()) {
        throw new RuntimeException("Nome é obrigatório!");
    }

    if (usuario.getEmail() == null || usuario.getEmail().isBlank()
            || !usuario.getEmail().matches("^[\\w.+-]+@[\\w.-]+\\.[a-zA-Z]{2,}$")) {
        throw new RuntimeException("Email inválido!");
    }

    if (usuario.getSenha() == null || usuario.getSenha().length() < 8) {
        throw new RuntimeException("A senha deve ter pelo menos 8 caracteres!");
    }

    if (usuarioRepository.existsByEmail(usuario.getEmail())) {
        throw new RuntimeException("Email já cadastrado!");
    }

    usuario.setPerfil(Perfil.USUARIO);
    usuario.setAtivo(true);
    usuario.setSenha(passwordEncoder.encode(usuario.getSenha()));

    return usuarioRepository.save(usuario);
}



    public List<Usuario> listarTodos() {
        return usuarioRepository.findAll();
    }

    public Usuario buscarPorId(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("usuario não econtrado ou inexistente"));
    }
    
public Usuario atualizar(Long id, Usuario dados) {

    Usuario usuario = buscarPorId(id);

    if (!usuario.getEmail().equals(dados.getEmail())
            && usuarioRepository.existsByEmail(dados.getEmail())) {

        throw new RuntimeException("Email já cadastrado!");
    }

    usuario.setNome(dados.getNome());
    usuario.setEmail(dados.getEmail());

    return usuarioRepository.save(usuario);
}


    public void excluir(Long id) {

    Usuario usuario = buscarPorId(id);

    usuarioRepository.delete(usuario);
}
public Usuario alterarPerfil(Long id, Perfil perfil) {

    if (perfil == null) {
        throw new RuntimeException("Perfil inválido!");
    }

    Usuario usuario = buscarPorId(id);

    usuario.setPerfil(perfil);

    return usuarioRepository.save(usuario);
}
public Usuario alterarStatus(Long id, boolean ativo) {

    Usuario usuario = buscarPorId(id);

    usuario.setAtivo(ativo);

    return usuarioRepository.save(usuario);
}


public Usuario buscarPorEmail(String email) {

    return usuarioRepository.findByEmail(email)
            .orElseThrow(() ->
                    new RuntimeException("Usuário não encontrado!")
            );
}

public Usuario atualizarProprioPerfil(
        String emailAtual,
        String novoNome,
        String novoEmail) {

    Usuario usuario = buscarPorEmail(emailAtual);

    if (novoEmail == null || novoNome == null ||
            novoEmail.isBlank() || novoNome.isBlank()) {
        throw new RuntimeException("Nome e email são obrigatórios!");
    }

    if (!usuario.getEmail().equals(novoEmail)
            && usuarioRepository.existsByEmail(novoEmail)) {
        throw new RuntimeException("Email já cadastrado!");
    }

    usuario.setNome(novoNome);
    usuario.setEmail(novoEmail);

    return usuarioRepository.save(usuario);
}

public void alterarPropriaSenha(
        String email,
        String senhaAtual,
        String novaSenha) {

    Usuario usuario = buscarPorEmail(email);

    if (!passwordEncoder.matches(senhaAtual, usuario.getSenha())) {
        throw new RuntimeException("Senha atual incorreta!");
    }

    if (novaSenha == null || novaSenha.length() < 8) {
        throw new RuntimeException(
                "A nova senha deve possuir pelo menos 8 caracteres!"
        );
    }

    usuario.setSenha(passwordEncoder.encode(novaSenha));

    usuarioRepository.save(usuario);
}


}
