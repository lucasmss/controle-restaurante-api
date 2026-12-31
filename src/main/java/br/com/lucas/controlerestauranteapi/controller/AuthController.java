
package br.com.lucas.controlerestauranteapi.controller;

import br.com.lucas.controlerestauranteapi.dto.AuthResponse;
import br.com.lucas.controlerestauranteapi.dto.LoginRequest;
import br.com.lucas.controlerestauranteapi.exception.AuthenticationException;
import br.com.lucas.controlerestauranteapi.service.JwtService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Locale;
import java.util.Map;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthController(
            AuthenticationManager authenticationManager,
            JwtService jwtService) {

        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {

        if (request == null ||
                request.email() == null ||
                request.email().isBlank() ||
                request.senha() == null ||
                request.senha().isBlank()) {

            return ResponseEntity.badRequest()
                    .body(Map.of("message", "Informe e-mail e senha."));
        }

        try {

            Authentication authentication =
                    authenticationManager.authenticate(
                            new UsernamePasswordAuthenticationToken(
                                    request.email().trim().toLowerCase(Locale.ROOT),
                                    request.senha()
                            )
                    );

            String token = jwtService.gerarToken(authentication);

            List<String> roles = authentication.getAuthorities()
                    .stream()
                    .map(GrantedAuthority::getAuthority)
                    .toList();

            AuthResponse response = new AuthResponse(
                    token,
                    "Bearer",
                    jwtService.getExpirationSeconds(),
                    authentication.getName(),
                    roles
            );

            return ResponseEntity.ok(response);

        } catch (AuthenticationException erro) {

            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of(
                            "message",
                            "E-mail ou senha inválidos."
                    ));

        }

    }

}
