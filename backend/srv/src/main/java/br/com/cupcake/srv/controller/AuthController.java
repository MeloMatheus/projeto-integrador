package br.com.cupcake.srv.controller;

import br.com.cupcake.srv.request.auth.LoginRequest;
import br.com.cupcake.srv.request.auth.RegistroRequest;
import br.com.cupcake.srv.request.auth.ResetSenhaRequest;
import br.com.cupcake.srv.response.UsuarioResponse;
import br.com.cupcake.srv.response.auth.AuthResponse;
import br.com.cupcake.srv.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public UsuarioResponse registrar(@Valid @RequestBody RegistroRequest request) {
        return authService.registrar(request);
    }

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.autenticar(request.email(), request.senha());
    }

    @PostMapping("/reset-password")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void redefinirSenha(@Valid @RequestBody ResetSenhaRequest request) {
        authService.redefinirSenha(request.email(), request.senha());
    }
}
