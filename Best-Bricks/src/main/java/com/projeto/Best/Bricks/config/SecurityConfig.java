package com.projeto.Best.Bricks.config;

import com.projeto.Best.Bricks.model.Customer;
import com.projeto.Best.Bricks.service.CartService;
import com.projeto.Best.Bricks.service.CustomerService;
import jakarta.servlet.http.HttpSession;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.security.web.authentication.SavedRequestAwareAuthenticationSuccessHandler;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    public static final String CART_SESSION_KEY = "BESTBRICKS_CART_TOKEN";

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationSuccessHandler authenticationSuccessHandler(CartService cartService,
                                                                     CustomerService customerService) {
        SavedRequestAwareAuthenticationSuccessHandler delegate = new SavedRequestAwareAuthenticationSuccessHandler();
        delegate.setDefaultTargetUrl("/conta");

        return (request, response, authentication) -> {
            HttpSession session = request.getSession(false);
            if (session != null) {
                Object tokenObj = session.getAttribute(CART_SESSION_KEY);
                if (tokenObj instanceof String token && !token.isBlank()) {
                    Customer customer = customerService.findOptionalByEmail(authentication.getName()).orElse(null);
                    if (customer != null) {
                        cartService.mergeGuestCartIntoCustomer(token, customer);
                    }
                }
            }
            delegate.onAuthenticationSuccess(request, response, authentication);
        };
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http,
                                                   AuthenticationSuccessHandler successHandler) throws Exception {
        http
            .authorizeHttpRequests(auth -> auth
                .requestMatchers(
                    "/", "/catalogo/**", "/linhas/**", "/produto/**",
                    "/carrinho/**", "/sobre", "/contato", "/privacidade", "/termos", "/faq",
                    "/entrar", "/cadastro", "/css/**", "/js/**", "/images/**"
                ).permitAll()
                .requestMatchers("/admin/**").hasRole("ADMIN")
                .requestMatchers("/conta/**", "/checkout/**", "/pedidos/**").authenticated()
                .anyRequest().authenticated()
            )
            .formLogin(form -> form
                .loginPage("/entrar")
                .loginProcessingUrl("/entrar")
                .usernameParameter("email")
                .passwordParameter("password")
                .successHandler(successHandler)
                .failureUrl("/entrar?erro=true")
                .permitAll()
            )
            .logout(logout -> logout
                .logoutUrl("/sair")
                .logoutSuccessUrl("/entrar?logout=true")
                .invalidateHttpSession(true)
                .deleteCookies("JSESSIONID")
                .permitAll()
            )
            .exceptionHandling(ex -> ex
                .accessDeniedPage("/acesso-negado")
            );

        return http.build();
    }
}
