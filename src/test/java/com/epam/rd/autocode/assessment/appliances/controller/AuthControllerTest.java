package com.epam.rd.autocode.assessment.appliances.controller;

import com.epam.rd.autocode.assessment.appliances.config.CustomUserDetails;
import com.epam.rd.autocode.assessment.appliances.config.CustomUserDetailsService;
import com.epam.rd.autocode.assessment.appliances.security.JwtService;
import com.epam.rd.autocode.assessment.appliances.service.ClientService;
import com.epam.rd.autocode.assessment.appliances.service.OrderService;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.MessageSource;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;
import java.util.Locale;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;


@ExtendWith(MockitoExtension.class)
class AuthControllerTest {

    private MockMvc mockMvc;

    @Mock private OrderService orderService;
    @Mock private ClientService clientService;
    @Mock private AuthenticationManager authManager;
    @Mock private JwtService jwtService;
    @Mock private CustomUserDetailsService userDetailsService;
    @Mock private MessageSource messageSource;

    @InjectMocks
    private AuthController controller;

    private CustomUserDetails user;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();

        user = new CustomUserDetails(
                "Test",
                "password",
                List.of(new SimpleGrantedAuthority("ROLE_CL")),
                null,
                1L
        );

        SecurityContextHolder.clearContext();
    }

    @Test
    void shouldLoginAndSetCookies() throws Exception {
        when(authManager.authenticate(any())).thenReturn(mock(Authentication.class));
        when(userDetailsService.loadUserByUsername("user@example.com")).thenReturn(user);
        when(jwtService.generateAccessToken(user)).thenReturn("access");
        when(jwtService.generateRefreshToken(user)).thenReturn("refresh");

        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"user@example.com","password":"123"}
                                """))
                .andExpect(status().isOk())
                .andExpect(cookie().value("access_token", "access"))
                .andExpect(cookie().value("refresh_token", "refresh"));
    }

    @Test
    void shouldRejectBadLogin() throws Exception {
        doThrow(new BadCredentialsException("bad"))
                .when(authManager).authenticate(any());

        when(messageSource.getMessage(eq("login.error"), any(), any(Locale.class)))
                .thenReturn("bad credentials");

        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"wrong@mail.com","password":"nope"}
                                """))
                .andExpect(status().isUnauthorized())
                .andExpect(content().string(containsString("bad credentials")));
    }

    @Test
    void shouldRefreshAccessToken() throws Exception {
        when(jwtService.isTokenValid("rt")).thenReturn(true);
        when(jwtService.extractUsername("rt")).thenReturn("user@example.com");
        when(userDetailsService.loadUserByUsername("user@example.com")).thenReturn(user);
        when(jwtService.generateAccessToken(user)).thenReturn("new-access");

        mockMvc.perform(post("/auth/refresh")
                        .cookie(new Cookie("refresh_token", "rt")))
                .andExpect(status().isOk())
                .andExpect(cookie().value("access_token", "new-access"));
    }

    @Test
    void shouldNotRefreshWithoutToken() throws Exception {
        mockMvc.perform(post("/auth/refresh"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldNotRefreshWithInvalidToken() throws Exception {
        when(jwtService.isTokenValid("bad")).thenReturn(false);

        mockMvc.perform(post("/auth/refresh")
                        .cookie(new Cookie("refresh_token", "bad")))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldLogout() throws Exception {
        mockMvc.perform(post("/auth/logout"))
                .andExpect(status().isOk())
                .andExpect(cookie().maxAge("access_token", 0))
                .andExpect(cookie().maxAge("refresh_token", 0));
    }

    @Test
    void shouldRegisterClient() throws Exception {
        when(userDetailsService.loadUserByUsername("new@mail.com")).thenReturn(user);
        when(jwtService.generateAccessToken(user)).thenReturn("a");
        when(jwtService.generateRefreshToken(user)).thenReturn("r");

        mockMvc.perform(post("/auth/reg-client")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name":"Alice",
                                  "email":"new@mail.com",
                                  "password":"123456",
                                  "confirmPassword":"123456",
                                  "card":"1234567890123456"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(content().string("OK"));

        verify(clientService).registerClient(any(), eq("123456"), eq("1234567890123456"));
    }

    @Test
    void shouldFailWhenNameEmpty() throws Exception {
        when(messageSource.getMessage(eq("user.name.notblank"), any(), any(Locale.class)))
                .thenReturn("name required");

        mockMvc.perform(post("/auth/reg-client")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name":" ",
                                  "email":"a@mail.com",
                                  "password":"123456",
                                  "confirmPassword":"123456",
                                  "card":"1234567890123456"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(content().string(containsString("name required")));
    }

    @Test
    void shouldFailWhenCardInvalid() throws Exception {
        when(messageSource.getMessage(eq("card.invalid"), any(), any(Locale.class)))
                .thenReturn("bad card");

        mockMvc.perform(post("/auth/reg-client")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name":"Alice",
                                  "email":"a@mail.com",
                                  "password":"123456",
                                  "confirmPassword":"123456",
                                  "card":"abc"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(content().string(containsString("bad card")));
    }

    @Test
    void shouldAddToCart() throws Exception {
        Authentication auth = new UsernamePasswordAuthenticationToken(
                user, null, user.getAuthorities());

        SecurityContextHolder.getContext().setAuthentication(auth);

        mockMvc.perform(post("/auth/add/10"))
                .andExpect(status().isOk());

//        verify(orderService).addToCart(1L, 10L);
    }

    @Test
    void register_nullEmail_returns400() throws Exception {
        when(messageSource.getMessage(eq("user.email.notblank"), any(), any(Locale.class)))
                .thenReturn("Email is required");

        mockMvc.perform(post("/auth/reg-client")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                              "name": "Alice",
                              "password": "password123",
                              "confirmPassword": "password123",
                              "card": "1234567890123456"
                            }
                            """))
                .andExpect(status().isBadRequest())
                .andExpect(content().string(containsString("Email is required")));
    }

    @Test
    void register_blankEmail_returns400_v2() throws Exception {
        when(messageSource.getMessage(eq("user.email.notblank"), any(), any(Locale.class)))
                .thenReturn("Email is required");

        mockMvc.perform(post("/auth/reg-client")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                              "name": "Alice",
                              "email": "   ",
                              "password": "password123",
                              "confirmPassword": "password123",
                              "card": "1234567890123456"
                            }
                            """))
                .andExpect(status().isBadRequest())
                .andExpect(content().string(containsString("Email is required")));
    }

    @Test
    void register_nullPassword_returns400() throws Exception {
        when(messageSource.getMessage(eq("password.invalid"), any(), any(Locale.class)))
                .thenReturn("Password invalid");

        mockMvc.perform(post("/auth/reg-client")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                              "name": "Alice",
                              "email": "a@b.com",
                              "confirmPassword": "password123",
                              "card": "1234567890123456"
                            }
                            """))
                .andExpect(status().isBadRequest())
                .andExpect(content().string(containsString("Password invalid")));
    }


    @Test
    void register_emptyPassword_returns400() throws Exception {
        when(messageSource.getMessage(eq("password.invalid"), any(), any(Locale.class)))
                .thenReturn("Password invalid");

        mockMvc.perform(post("/auth/reg-client")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                              "name": "Alice",
                              "email": "a@b.com",
                              "password": "",
                              "confirmPassword": "",
                              "card": "1234567890123456"
                            }
                            """))
                .andExpect(status().isBadRequest())
                .andExpect(content().string(containsString("Password invalid")));
    }

    @Test
    void register_passwordTooShort_returns400() throws Exception {
        when(messageSource.getMessage(eq("password.invalid"), any(), any(Locale.class)))
                .thenReturn("Password invalid");

        mockMvc.perform(post("/auth/reg-client")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                              "name": "Alice",
                              "email": "a@b.com",
                              "password": "123",
                              "confirmPassword": "123",
                              "card": "1234567890123456"
                            }
                            """))
                .andExpect(status().isBadRequest())
                .andExpect(content().string(containsString("Password invalid")));
    }

    @Test
    void register_nullConfirmPassword_returns400() throws Exception {
        when(messageSource.getMessage(eq("password.mismatch"), any(), any(Locale.class)))
                .thenReturn("Passwords do not match");

        mockMvc.perform(post("/auth/reg-client")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                              "name": "Alice",
                              "email": "a@b.com",
                              "password": "password123",
                              "card": "1234567890123456"
                            }
                            """))
                .andExpect(status().isBadRequest())
                .andExpect(content().string(containsString("Passwords do not match")));
    }

    @Test
    void register_passwordMismatch_returns400_v2() throws Exception {
        when(messageSource.getMessage(eq("password.mismatch"), any(), any(Locale.class)))
                .thenReturn("Passwords do not match");

        mockMvc.perform(post("/auth/reg-client")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                              "name": "Alice",
                              "email": "a@b.com",
                              "password": "password123",
                              "confirmPassword": "different123",
                              "card": "1234567890123456"
                            }
                            """))
                .andExpect(status().isBadRequest())
                .andExpect(content().string(containsString("Passwords do not match")));
    }

}