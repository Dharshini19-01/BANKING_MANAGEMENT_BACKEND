package com.banking.system.controller;

import com.banking.system.dto.AuthRequest;
import com.banking.system.dto.AuthResponse;
import com.banking.system.dto.CustomerDTO;
import com.banking.system.dto.ResponseWrapper;
import com.banking.system.dto.SignupRequest;
import com.banking.system.entity.User;
import com.banking.system.repository.UserRepository;
import com.banking.system.security.JwtService;
import com.banking.system.service.CustomerService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final JwtService jwtService;
    private final CustomerService customerService;

    @PostMapping("/login")
    public ResponseEntity<ResponseWrapper<AuthResponse>> login(@Valid @RequestBody AuthRequest authRequest) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        authRequest.getEmail(),
                        authRequest.getPassword()
                )
        );

        User user = userRepository.findByEmail(authRequest.getEmail())
                .orElseThrow(() -> new UsernameNotFoundException("User not found with email: " + authRequest.getEmail()));

        Map<String, Object> extraClaims = new HashMap<>();
        extraClaims.put("role", user.getRole().name());
        String token = jwtService.generateToken(extraClaims, user);

        Long customerId = user.getCustomer() != null ? user.getCustomer().getCustomerId() : null;

        AuthResponse authResponse = AuthResponse.builder()
                .token(token)
                .email(user.getEmail())
                .customerId(customerId)
                .role(user.getRole())
                .build();

        return ResponseEntity.ok(ResponseWrapper.success(authResponse, "Login successful"));
    }

    @PostMapping({"/signup", "/register"})
    public ResponseEntity<ResponseWrapper<CustomerDTO>> signup(@Valid @RequestBody SignupRequest signupRequest) {
        CustomerDTO createdCustomer = customerService.registerCustomer(signupRequest);
        return new ResponseEntity<>(
                ResponseWrapper.success(createdCustomer, "Customer created successfully"),
                HttpStatus.CREATED
        );
    }
}
