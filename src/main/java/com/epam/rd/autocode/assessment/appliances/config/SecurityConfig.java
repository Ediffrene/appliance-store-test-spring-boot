package com.epam.rd.autocode.assessment.appliances.config;

import com.epam.rd.autocode.assessment.appliances.service.AuthService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.savedrequest.HttpSessionRequestCache;
import org.springframework.security.web.savedrequest.RequestCache;

import java.util.stream.Collectors;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity(securedEnabled = true)
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http, AuthService authService) throws Exception {
        http
                .csrf(csrf -> csrf.ignoringRequestMatchers("/api/**"))
                .anonymous(Customizer.withDefaults())
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/login", "/css/**", "/", "/favicon.ico", "/register", "/appliances/**", "/images/**", "/error/**", "/clients/*/edit", "/clients/reg-client").permitAll()
                        .requestMatchers("/employees/**").hasRole("AD")
                        .requestMatchers("/clients/**", "/orders/*/approved", "/manufacturers/**").hasAnyRole("AD", "EM")
                        .requestMatchers("/orders/add/**").hasRole("CL")
                        .requestMatchers("/orders/**").hasAnyRole("AD", "EM", "CL")
                        .anyRequest().authenticated()
                )
                .formLogin(form -> form
                        .loginPage("/login")
                        .successHandler((request, response, authentication) -> {
                            String username = authentication.getName();
                            String roles = authentication.getAuthorities()
                                    .stream()
                                    .map(GrantedAuthority::getAuthority)
                                    .collect(Collectors.joining(", "));
                            authService.loginSuccess(username, roles);
                            response.sendRedirect("/");
                        })
                        .failureHandler((request, response, exception) -> {
                            String username = request.getParameter("username");
                            authService.loginFailed(username);
                            response.sendRedirect("/login?error");
                        })
                        .permitAll()
                )
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/login?logout")
                        .permitAll()
                        .invalidateHttpSession(true)
                        .deleteCookies("JSESSIONID")
                )
                .requestCache(cache -> cache.requestCache(requestCache()))
                .exceptionHandling(ex -> ex
                        .accessDeniedHandler((request, response, exception) -> {
                            response.sendRedirect("/error/403");
                        })
                        .authenticationEntryPoint((request, response, exception) -> {
                            response.sendRedirect("/login");
                        })
                );

        return http.build();
    }

//    @Bean
//    public UserDetailsService userDetailsService() {
//        UserDetails admin = User.withUsername("admin")
//                .password(passwordEncoder().encode("admin"))
//                .roles("AD")
//                .build();
//
//        UserDetails employee = User.withUsername("employee")
//                .password(passwordEncoder().encode("1234"))
//                .roles("EM")
//                .build();
//
//        UserDetails client = User.withUsername("client")
//                .password(passwordEncoder().encode("4321"))
//                .roles("CL")
//                .build();
//
//        return new InMemoryUserDetailsManager(admin, employee, client);
//    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public RequestCache requestCache() {
        HttpSessionRequestCache cache = new HttpSessionRequestCache();
        cache.setRequestMatcher(request ->
                !request.getRequestURI().contains(".well-known")
        );
        return cache;
    }

}
