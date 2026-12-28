package br.com.lucas.controlerestauranteapi.service;

import br.com.lucas.controlerestauranteapi.entity.Usuario;
import br.com.lucas.controlerestauranteapi.enums.Role;
import br.com.lucas.controlerestauranteapi.exception.EmailJaCadastradoException;
import br.com.lucas.controlerestauranteapi.repository.UsuarioRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UsuarioServiceTeste {

    @InjectMocks
    private UsuarioService usuarioService;

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Test
    void deveCriarUsuario() {

        when(usuarioRepository.existsByEmail("lucashxh@gmail.com"))
                .thenReturn(false);

        when(passwordEncoder.encode("123456"))
                .thenReturn("senha-criptografada");

        when(usuarioRepository.save(any(Usuario.class)))
                .thenAnswer(i -> i.getArgument(0));

        Usuario usuarioCriado = usuarioService.cadastrarUsuario(
                "Rei Formiga",
                "lucashxh@gmail.com",
                "123456",
                Role.ATENDENTE
        );

        assertNotNull(usuarioCriado);
        assertEquals("Rei Formiga", usuarioCriado.getNome());
        assertEquals("lucashxh@gmail.com", usuarioCriado.getEmail());
        assertEquals("senha-criptografada", usuarioCriado.getSenha());
        assertEquals(Role.ATENDENTE, usuarioCriado.getRole());
        assertTrue(usuarioCriado.getAtivo());

        verify(usuarioRepository).existsByEmail("lucashxh@gmail.com");
        verify(passwordEncoder).encode("123456");
        verify(usuarioRepository).save(any(Usuario.class));
    }

    @Test
    void deveRetornarEmailJaCadastrado() {

        when(usuarioRepository.existsByEmail("lucashxh@gmail.com"))
                .thenReturn(true);

        assertThrows(EmailJaCadastradoException.class,
                () -> usuarioService.cadastrarUsuario(
                        "Rei Formiga",
                        "lucashxh@gmail.com",
                        "123456",
                        Role.ATENDENTE));


        verify(usuarioRepository).existsByEmail("lucashxh@gmail.com");
        verify(usuarioRepository, never()).save(any(Usuario.class));
        verify(passwordEncoder, never()).encode(anyString());

    }
}