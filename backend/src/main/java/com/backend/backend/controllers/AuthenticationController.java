package com.backend.backend.controllers;

import com.backend.backend.dtos.LoginUserDto;
import com.backend.backend.dtos.RegisterUserDto;
import com.backend.backend.dtos.ResendDto;
import com.backend.backend.dtos.VerifyDto;
import com.backend.backend.models.User;
import com.backend.backend.repositories.UserRepository;
import com.backend.backend.services.AuthenticationService;
import com.backend.backend.services.EmailService;
import com.backend.backend.services.JwtService;
import com.backend.backend.services.UserService;
import jakarta.security.auth.message.AuthStatus;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RequestMapping("/auth")
@RestController
public class AuthenticationController {
    private final JwtService jwtService;
    private final AuthenticationService authenticationService;
    private final EmailService emailService;
    private final UserService userService;

    public AuthenticationController(JwtService jwtService, AuthenticationService authenticationService, EmailService emailService, UserService userService) {
        this.jwtService = jwtService;
        this.authenticationService = authenticationService;
        this.emailService = emailService;
        this.userService = userService;
    }

    @PostMapping("/signup")
    public ResponseEntity<User> register(@Valid @RequestBody RegisterUserDto registerUserDto) {
        User registeredUser = authenticationService.signup(registerUserDto);
        emailService.sendVerificationEmailTemplate(registeredUser);
        return ResponseEntity.ok(registeredUser);
    }

    @PostMapping("/login")
    public ResponseEntity<?> authenticate(@RequestBody LoginUserDto loginUserDto, HttpServletResponse response) {
        User authenticatedUser = authenticationService.authenticate(loginUserDto);
        String jwtToken = jwtService.generateToken(authenticatedUser);

        // Use ResponseCookie instead of regular Cookie
        ResponseCookie jwtCookie = ResponseCookie.from("jwt", jwtToken)
                .httpOnly(true)
                .secure(false) // false for local development
                .path("/")
                .maxAge((int) (jwtService.getExpirationTime() / 1000))
                .sameSite("Lax") // Changed from "Strict" to "Lax"
                .build();

        response.addHeader(HttpHeaders.SET_COOKIE, jwtCookie.toString());

        Map<String, Object> responseBody = new HashMap<>();
        responseBody.put("message", "Authenticated successfully");
        responseBody.put("username", authenticatedUser.getUsername());
        responseBody.put("email", authenticatedUser.getEmail());

        return ResponseEntity.ok().body(responseBody);
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout(HttpServletResponse response) {
        Cookie jwtCookie = new Cookie("jwt", "");
        jwtCookie.setHttpOnly(true);
        jwtCookie.setSecure(true);
        jwtCookie.setPath("/");
        jwtCookie.setMaxAge(0);

        response.addCookie(jwtCookie);

        return ResponseEntity.ok("Log out");
    }

    @GetMapping("/jwt")
    public ResponseEntity<?> verifyAuth(@CookieValue(value = "jwt", required = false) String token) {
        System.out.println(token);
        if (token != null && jwtService.isTokenValid(token)) {
            String username = jwtService.extractUsername(token);
            User user = userService.findByUsername(username);

            return ResponseEntity.ok(user);
        } else {
            return ResponseEntity.ok("Something went wrong.");
        }
    }

    @PostMapping("/verify")
    public ResponseEntity<?> verify(@RequestBody VerifyDto verifyDto) {
        User user = authenticationService.verify(verifyDto);
        return ResponseEntity.ok(user);
    }

    @PostMapping("/resend")
    public ResponseEntity<?> resend(@RequestBody ResendDto resendDto) {
        authenticationService.resend(resendDto);
        return ResponseEntity.ok("Code resent successfully");
    }
}