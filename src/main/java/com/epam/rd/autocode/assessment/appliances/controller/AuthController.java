package com.epam.rd.autocode.assessment.appliances.controller;

import com.epam.rd.autocode.assessment.appliances.aspect.Loggable;
import com.epam.rd.autocode.assessment.appliances.config.CustomUserDetails;
import com.epam.rd.autocode.assessment.appliances.config.CustomUserDetailsService;
import com.epam.rd.autocode.assessment.appliances.dto.ClientDTO;
import com.epam.rd.autocode.assessment.appliances.dto.LoginRequest;
import com.epam.rd.autocode.assessment.appliances.security.JwtService;
import com.epam.rd.autocode.assessment.appliances.service.ClientService;
import com.epam.rd.autocode.assessment.appliances.service.OrderService;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.MessageSource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.annotation.Secured;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.Locale;
import java.util.Map;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final OrderService orderService;
    private final ClientService clientService;
    private final AuthenticationManager authManager;
    private final JwtService jwtService;
    private final CustomUserDetailsService userDetailsService;
    private final MessageSource messageSource;

    public AuthController(OrderService orderService, ClientService clientService, AuthenticationManager authManager,
                          JwtService jwtService,
                          CustomUserDetailsService userDetailsService, MessageSource messageSource) {
        this.orderService = orderService;
        this.clientService = clientService;
        this.authManager = authManager;
        this.jwtService = jwtService;
        this.userDetailsService = userDetailsService;
        this.messageSource = messageSource;
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request,
                                      HttpServletRequest httpRequest,
                                      HttpServletResponse response)  throws IOException {
        Locale locale = httpRequest.getLocale();

        try {
            authManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            request.getEmail(),
                            request.getPassword()
                    )
            );
        } catch (Exception e) {
            String msg = messageSource.getMessage(
                    "login.error",
                    null,
                    locale
            );

            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body(msg);
        }

        CustomUserDetails user =
                (CustomUserDetails) userDetailsService.loadUserByUsername(request.getEmail());

        String accessToken = jwtService.generateAccessToken(user);
        String refreshToken = jwtService.generateRefreshToken(user);

        addCookie(response, "access_token", accessToken, 60 * 60);
        addCookie(response, "refresh_token", refreshToken, 7 * 24 * 60 * 60);

        return ResponseEntity.ok().build();
    }

    @PostMapping("/refresh")
    public ResponseEntity<Void> refresh(HttpServletRequest request,
                                        HttpServletResponse response) {

        String refreshToken = null;

        if (request.getCookies() != null) {
            for (Cookie cookie : request.getCookies()) {
                if ("refresh_token".equals(cookie.getName())) {
                    refreshToken = cookie.getValue();
                }
            }
        }

        if (refreshToken == null || !jwtService.isTokenValid(refreshToken)) {
            return ResponseEntity.status(401).build();
        }

        String username = jwtService.extractUsername(refreshToken);

        CustomUserDetails user =
                (CustomUserDetails) userDetailsService.loadUserByUsername(username);

        String newAccessToken = jwtService.generateAccessToken(user);

        addCookie(response, "access_token", newAccessToken, 15 * 60);

        return ResponseEntity.ok().build();
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(HttpServletResponse response) {

        clearCookie(response, "access_token");
        clearCookie(response, "refresh_token");

        SecurityContextHolder.clearContext();

        return ResponseEntity.ok().build();
    }

    @PostMapping("/reg-client")
    public ResponseEntity<?> register(@RequestBody Map<String, String> body,
                                      HttpServletResponse response,
                                      Locale locale) {

        String name = body.get("name");
        String email = body.get("email");
        String password = body.get("password");
        String confirmPassword = body.get("confirmPassword");
        String card = body.get("card");

        if (name == null || name.isBlank()) {
            return ResponseEntity.badRequest().body(
                    messageSource.getMessage("user.name.notblank", null, locale)
            );
        }

        if (email == null || email.isBlank()) {
            return ResponseEntity.badRequest().body(
                    messageSource.getMessage("user.email.notblank", null, locale)
            );
        }

        if (password == null || password.length() < 6) {
            return ResponseEntity.badRequest().body(
                    messageSource.getMessage("password.invalid", null, locale)
            );
        }

        if (!password.equals(confirmPassword)) {
            return ResponseEntity.badRequest().body(
                    messageSource.getMessage("password.mismatch", null, locale)
            );
        }

        if (card == null || !card.matches("\\d{16}")) {
            return ResponseEntity.badRequest().body(
                    messageSource.getMessage("card.invalid", null, locale)
            );
        }

        ClientDTO client = ClientDTO.builder()
                .name(name)
                .email(email)
                .cardMask(card)
                .build();

        clientService.registerClient(client, password, card);

        CustomUserDetails user =
                (CustomUserDetails) userDetailsService.loadUserByUsername(email);

        String accessToken = jwtService.generateAccessToken(user);

        ResponseCookie cookie = ResponseCookie.from("access_token", accessToken)
                .httpOnly(true)
                .path("/")
                .maxAge(60 * 60)
                .build();

        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());

        String refreshToken = jwtService.generateRefreshToken(user);

        ResponseCookie refreshCookie = ResponseCookie.from("refresh_token", refreshToken)
                .httpOnly(true)
                .path("/")
                .maxAge(60 * 60 * 24 * 7)
                .build();

        response.addHeader(HttpHeaders.SET_COOKIE, refreshCookie.toString());

        return ResponseEntity.ok("OK");
    }

    @Secured("ROLE_CL")
    @PostMapping("/add/{applianceId}")
    @ResponseBody
    public ResponseEntity<Void> addToCart(@PathVariable Long applianceId) {

        Long clientId = getCurrentClientId();

        orderService.addToCart(clientId, applianceId);

        return ResponseEntity.ok().build();
    }

    @Loggable
    private Long getCurrentClientId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        CustomUserDetails user = (CustomUserDetails) auth.getPrincipal();
        return user.getClientId();
    }

    private void addCookie(HttpServletResponse response,
                           String name,
                           String value,
                           int maxAgeSeconds) {

        Cookie cookie = new Cookie(name, value);
        cookie.setHttpOnly(true);
        cookie.setPath("/");
        cookie.setMaxAge(maxAgeSeconds);
        cookie.setSecure(false);

        response.addCookie(cookie);
    }

    private void clearCookie(HttpServletResponse response, String name) {
        Cookie cookie = new Cookie(name, null);
        cookie.setHttpOnly(true);
        cookie.setPath("/");
        cookie.setMaxAge(0);
        response.addCookie(cookie);
    }

}