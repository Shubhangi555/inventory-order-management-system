
package com.shubhangi.inventorymanagement.controller;

import com.shubhangi.inventorymanagement.dto.AuthResponse;
import com.shubhangi.inventorymanagement.dto.LoginRequest;
import com.shubhangi.inventorymanagement.dto.RegisterRequest;
import com.shubhangi.inventorymanagement.service.AuthService;
import com.shubhangi.inventorymanagement.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
// exposes registration and login endpoints.
public class AuthController {

    private final UserService userService;
    private final AuthService authService;

    public AuthController(
            UserService userService,
            AuthService authService
    ) {
        this.userService = userService;
        this.authService = authService;
    }

    @PostMapping("/register")
    public ResponseEntity<String> registerUser(
            @Valid @RequestBody RegisterRequest request
    ) {
        userService.registerUser(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body("User registered successfully");
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(
            @Valid @RequestBody LoginRequest request
    ) {
        AuthResponse response = authService.login(request);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/profile")
    public ResponseEntity<String> getProfile() {
        return ResponseEntity.ok("You are authenticated successfully!");
    }
}
