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
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        http
                .authorizeHttpRequests(auth -> auth

                        // AUTENTICAÇÃO
                        .requestMatchers("/auth/**").permitAll()

                        // USUÁRIOS - SOMENTE ADMIN
                        .requestMatchers("/usuarios", "/usuarios/**")
                        .hasRole("ADMIN")

                        // PRODUTOS - VISUALIZAÇÃO PARA TODOS
                        .requestMatchers(HttpMethod.GET,
                                "/produtos",
                                "/produtos/*"
                        ).hasAnyRole("ADMIN", "ATENDENTE", "CAIXA")

                        // PRODUTOS - GERENCIAMENTO SOMENTE ADMIN
                        .requestMatchers(HttpMethod.POST, "/produtos/**")
                        .hasRole("ADMIN")

                        .requestMatchers(HttpMethod.PUT, "/produtos/**")
                        .hasRole("ADMIN")

                        .requestMatchers(HttpMethod.DELETE, "/produtos/**")
                        .hasRole("ADMIN")

                        // MESAS - CONSULTA PARA TODOS
                        .requestMatchers(HttpMethod.GET,
                                "/mesas",
                                "/mesas/*",
                                "/mesa/*",
                                "/mesas/*/consumo",
                                "/mesas/disponiveis",
                                "/mesas/consumos",
                                "/mesas/*/consumos",
                                "/mesas/*/pedidos"
                        ).hasAnyRole("ADMIN", "ATENDENTE", "CAIXA")

                        // MESAS - CADASTRO SOMENTE ADMIN
                        .requestMatchers(HttpMethod.POST, "/mesas")
                        .hasRole("ADMIN")

                        // MESAS - ATUALIZAÇÃO ADMIN E ATENDENTE
                        .requestMatchers(HttpMethod.PUT, "/mesas/*")
                        .hasAnyRole("ADMIN", "ATENDENTE")

                        .requestMatchers(HttpMethod.DELETE, "/mesas/*")
                        .hasRole("ADMIN")

                        // CONSUMOS - ABRIR CONSUMO
                        .requestMatchers(HttpMethod.POST, "/mesas/*/consumos")
                        .hasAnyRole("ADMIN", "ATENDENTE")

                        // CONSUMOS - ATUALIZAR VALOR
                        .requestMatchers(HttpMethod.PUT, "/mesas/*/consumo")
                        .hasAnyRole("ADMIN", "ATENDENTE")

                        // CONSUMOS - EXCLUIR
                        .requestMatchers(HttpMethod.DELETE, "/consumos/*")
                        .hasRole("ADMIN")

                        // PEDIDOS - CRIAR
                        .requestMatchers(HttpMethod.POST, "/consumos/*/pedidos")
                        .hasAnyRole("ADMIN", "ATENDENTE")

                        // PEDIDOS - ATUALIZAR
                        .requestMatchers(HttpMethod.PUT,
                                "/pedidos/pedido",
                                "/itemPedido/*/atualizarItemPedido"
                        ).hasAnyRole("ADMIN", "ATENDENTE")

                        // PEDIDOS - REMOVER
                        .requestMatchers(HttpMethod.DELETE, "/pedidos/*")
                        .hasAnyRole("ADMIN", "ATENDENTE")

                        // PAGAMENTOS - ADMIN E CAIXA
                        .requestMatchers(HttpMethod.POST, "/consumos/*/pagamento")
                        .hasAnyRole("ADMIN", "CAIXA")

                        // DEMAIS ROTAS - QUALQUER USUÁRIO AUTENTICADO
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