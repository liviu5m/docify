package com.backend.backend.services;

import com.backend.backend.dtos.LoginUserDto;
import com.backend.backend.dtos.RegisterUserDto;
import com.backend.backend.dtos.ResendDto;
import com.backend.backend.dtos.VerifyDto;
import com.backend.backend.models.User;
import com.backend.backend.repositories.UserRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Random;

@Service
public class AuthenticationService {
    private final UserRepository userRepository;
    private static final Random RANDOM = new Random();
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;

    public AuthenticationService(
            UserRepository userRepository,
            AuthenticationManager authenticationManager,
            PasswordEncoder passwordEncoder
    ) {
        this.authenticationManager = authenticationManager;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public User signup(RegisterUserDto input) {
        if(!input.getPassword().equals(input.getPasswordConfirmation())) throw new RuntimeException("Passwords do not match");
        if(userRepository.findByEmail(input.getEmail()).isPresent()) throw new RuntimeException("User with this email already exists");
        User user = new User(input.getName(), input.getEmail(), passwordEncoder.encode(input.getPassword()));
        user.setVerificationCode(generateVerificationCode());
        user.setCodeExpiresAt(LocalDateTime.now().plusMinutes(5));
        user.setEnabled(false);
        return userRepository.save(user);
    }

    public User authenticate(LoginUserDto input) {
        User user = userRepository.findByEmail(input.getEmail()).orElseThrow(() -> new RuntimeException("User not found"));
        if(!passwordEncoder.matches(input.getPassword(), user.getPassword())) throw new RuntimeException("Passwords do not match");
        if(!user.getEnabled()) throw new RuntimeException(user.getId()+" User is not enabled");
        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(input.getEmail(), input.getPassword()));
        return user;
    }

    public User verify(VerifyDto verifyDto) {
        User user = userRepository.findById(verifyDto.getUserId()).orElseThrow(() -> new RuntimeException("User not found"));
        if(LocalDateTime.now().isBefore(user.getCodeExpiresAt())) {
            if(verifyDto.getCode().equals(user.getVerificationCode())) {
                user.setVerificationCode(null);
                user.setCodeExpiresAt(null);
                user.setEnabled(true);
                userRepository.save(user);
            }else throw new RuntimeException("Codes do not match");
        }else throw new RuntimeException("Code has expired");
        return user;
    }

    public void resend(ResendDto resendDto) {
        User user = userRepository.findById(resendDto.getUserId()).orElseThrow(() -> new RuntimeException("User not found"));
        user.setVerificationCode(generateVerificationCode());
        user.setCodeExpiresAt(LocalDateTime.now().plusMinutes(5));
        userRepository.save(user);
    }

    public static String generateVerificationCode() {
        int code = RANDOM.nextInt(900000) + 100000;
        return String.valueOf(code);
    }
}