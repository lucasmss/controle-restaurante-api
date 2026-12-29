package br.com.lucas.controlerestauranteapi.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http) throws Exception {

        http
                .csrf(AbstractHttpConfigurer::disable)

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

                        .requestMatchers("/produtos/**")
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

                .httpBasic(Customizer.withDefaults())
                .formLogin(AbstractHttpConfigurer::disable);

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
