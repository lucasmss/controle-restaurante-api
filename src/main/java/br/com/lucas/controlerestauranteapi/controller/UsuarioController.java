package br.com.lucas.controlerestauranteapi.controller;

import br.com.lucas.controlerestauranteapi.dto.CadastrarUsuarioRequest;
import br.com.lucas.controlerestauranteapi.dto.UsuarioResponse;
import br.com.lucas.controlerestauranteapi.entity.Usuario;
import br.com.lucas.controlerestauranteapi.service.UsuarioService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/usuarios")
public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @PostMapping
    public ResponseEntity<UsuarioResponse> cadastrarUsuario(
            @RequestBody CadastrarUsuarioRequest request) {

        Usuario usuario = usuarioService.cadastrarUsuario(
                request.nome(),
                request.email(),
                request.senha(),
                request.role()
        );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(UsuarioResponse.from(usuario));
    }

    @GetMapping
    public List<Usuario> buscarUsuarios(){
        return usuarioService.buscarUsuarios();
    }
}