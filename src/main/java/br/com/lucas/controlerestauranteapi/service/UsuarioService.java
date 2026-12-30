package br.com.lucas.controlerestauranteapi.service;

import br.com.lucas.controlerestauranteapi.dto.AtualizarUsuarioRequest;
import br.com.lucas.controlerestauranteapi.entity.Usuario;
import br.com.lucas.controlerestauranteapi.enums.Role;
import br.com.lucas.controlerestauranteapi.exception.EmailJaCadastradoException;
import br.com.lucas.controlerestauranteapi.repository.UsuarioRepository;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Locale;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder) {

        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public Usuario cadastrarUsuario(
            String nome,
            String email,
            String senha,
            Role role) {

        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("Nome obrigatório.");
        }

        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Email obrigatório.");
        }

        if (senha == null || senha.isBlank()) {
            throw new IllegalArgumentException("Senha obrigatória.");
        }

        if (role == null) {
            throw new IllegalArgumentException("Perfil obrigatório.");
        }

        String emailNormalizado = email.trim().toLowerCase(Locale.ROOT);

        if (usuarioRepository.existsByEmail(emailNormalizado)) {
            throw new EmailJaCadastradoException("Email já cadastrado.");
        }

        Usuario usuario = new Usuario();

        usuario.setNome(nome.trim());
        usuario.setEmail(emailNormalizado);
        usuario.setSenha(passwordEncoder.encode(senha));
        usuario.setRole(role);
        usuario.setAtivo(true);

        return usuarioRepository.save(usuario);
    }

    public List<Usuario> buscarUsuarios(){
        return usuarioRepository.findAll();
    }

    public Usuario atualizarUsuario(
            Long id,
            AtualizarUsuarioRequest request) {

        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Usuário não encontrado.")
                );

        if (request.nome() != null) {

            if (request.nome().isBlank()) {
                throw new IllegalArgumentException("Nome obrigatório.");
            }

            usuario.setNome(request.nome().trim());
        }

        if (request.email() != null) {

            if (request.email().isBlank()) {
                throw new IllegalArgumentException("Email obrigatório.");
            }

            String emailNormalizado =
                    request.email().trim().toLowerCase(Locale.ROOT);

            if (usuarioRepository.existsByEmailAndIdNot(
                    emailNormalizado, id)) {
                throw new EmailJaCadastradoException(
                        "Email já cadastrado."
                );
            }

            usuario.setEmail(emailNormalizado);
        }

        if (request.senha() != null) {

            if (request.senha().isBlank()) {
                throw new IllegalArgumentException("Senha inválida.");
            }

            usuario.setSenha(passwordEncoder.encode(request.senha()));
        }

        if (request.role() != null) {
            usuario.setRole(request.role());
        }

        if (request.ativo() != null) {
            usuario.setAtivo(request.ativo());
        }

        return usuarioRepository.save(usuario);
    }

    public void deletarUsuario(Long id){

        var usuarioExiste = usuarioRepository.existsById(id);

        if(usuarioExiste){
            usuarioRepository.deleteById(id);
        }
    }
}