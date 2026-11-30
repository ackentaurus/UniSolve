package com.unisolve.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.unisolve.config.AuthenticatedUser;
import com.unisolve.dto.ApiResponse;
import com.unisolve.dto.LoginRequest;
import com.unisolve.dto.LoginResponse;
import com.unisolve.dto.RegistroRequest;
import com.unisolve.dto.UsuarioResponse;
import com.unisolve.service.AuthService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<LoginResponse>> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(ApiResponse.ok("Inicio de sesión exitoso", authService.login(request)));
    }

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<UsuarioResponse>> register(@Valid @RequestBody RegistroRequest request) {
        UsuarioResponse response = authService.registrar(request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(new ApiResponse<>(
                        201,
                        "Cuenta registrada correctamente. Un administrador debe habilitarla para iniciar sesión",
                        response
                ));
    }

    @GetMapping("/me")
    public ResponseEntity<ApiResponse<UsuarioResponse>> me(@AuthenticationPrincipal AuthenticatedUser authUser) {
        return ResponseEntity.ok(ApiResponse.ok(authService.perfilActual(authUser)));
    }
}
