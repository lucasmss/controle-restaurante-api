
package br.com.lucas.controlerestauranteapi.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            JwtAuthenticationConverter jwtAuthenticationConverter)
            throws Exception {

        http
                .cors(Customizer.withDefaults())

                .csrf(AbstractHttpConfigurer::disable)

                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )

                .authorizeHttpRequests(auth -> auth

                        // AUTENTICAÇÃO
                        .requestMatchers("/auth/**").permitAll()

                        // USUÁRIOS
                        .requestMatchers("/usuarios", "/usuarios/**")
                        .hasRole("ADMIN")

                        // PRODUTOS
                        .requestMatchers(HttpMethod.GET,
                                "/produtos", "/produtos/**")
                        .hasAnyRole("ADMIN", "ATENDENTE", "CAIXA")

                        .requestMatchers("/produtos", "/produtos/**")
                        .hasRole("ADMIN")

                        // MESAS
                        .requestMatchers(HttpMethod.GET,
                                "/mesas", "/mesas/**", "/mesa/**")
                        .hasAnyRole("ADMIN", "ATENDENTE", "CAIXA")

                        .requestMatchers(HttpMethod.POST, "/mesas")
                        .hasRole("ADMIN")

                        .requestMatchers(HttpMethod.PUT, "/mesas/**")
                        .hasAnyRole("ADMIN", "ATENDENTE")

                        .requestMatchers(HttpMethod.DELETE, "/mesas/**")
                        .hasRole("ADMIN")

                        // CONSUMOS
                        .requestMatchers(HttpMethod.POST, "/mesas/*/consumos")
                        .hasAnyRole("ADMIN", "ATENDENTE")

                        .requestMatchers(HttpMethod.PUT, "/mesas/*/consumo")
                        .hasAnyRole("ADMIN", "ATENDENTE")

                        .requestMatchers(HttpMethod.DELETE, "/consumos/**")
                        .hasRole("ADMIN")

                        // PEDIDOS
                        .requestMatchers(HttpMethod.POST, "/consumos/*/pedidos")
                        .hasAnyRole("ADMIN", "ATENDENTE")

                        .requestMatchers(HttpMethod.PUT,
                                "/pedidos/pedido",
                                "/itemPedido/*/atualizarItemPedido")
                        .hasAnyRole("ADMIN", "ATENDENTE")

                        .requestMatchers(HttpMethod.DELETE, "/pedidos/**")
                        .hasAnyRole("ADMIN", "ATENDENTE")

                        // PAGAMENTOS
                        .requestMatchers(HttpMethod.POST, "/consumos/*/pagamento")
                        .hasAnyRole("ADMIN", "CAIXA")

                        // DEMAIS ROTAS
                        .anyRequest().authenticated()
                )

                // AUTENTICAÇÃO JWT
                .oauth2ResourceServer(oauth2 -> oauth2
                        .jwt(jwt -> jwt
                                .jwtAuthenticationConverter(jwtAuthenticationConverter)
                        )
                )

                .formLogin(AbstractHttpConfigurer::disable);

        return http.build();
    }

    // CONVERSÃO DAS ROLES DO JWT
    @Bean
    public JwtAuthenticationConverter jwtAuthenticationConverter() {

        JwtGrantedAuthoritiesConverter authoritiesConverter =
                new JwtGrantedAuthoritiesConverter();

        authoritiesConverter.setAuthoritiesClaimName("roles");

        // As roles já possuem ROLE_ no JWT
        authoritiesConverter.setAuthorityPrefix("");

        JwtAuthenticationConverter converter =
                new JwtAuthenticationConverter();

        converter.setJwtGrantedAuthoritiesConverter(authoritiesConverter);

        return converter;
    }

    // AUTHENTICATION MANAGER PARA O LOGIN
    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration configuration) throws Exception {

        return configuration.getAuthenticationManager();
    }

    // PASSWORD ENCODER
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
