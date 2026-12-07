package br.com.cupcake.srv.service;

import br.com.cupcake.srv.model.PerfilModel;
import br.com.cupcake.srv.model.UsuarioModel;
import br.com.cupcake.srv.repository.PerfilRepository;
import br.com.cupcake.srv.repository.UsuarioRepository;
import br.com.cupcake.srv.request.auth.RegistroRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTests {
    @Mock
    private AuthenticationManager authenticationManager;
    @Mock
    private JwtEncoder jwtEncoder;
    @Mock
    private UsuarioRepository usuarioRepository;
    @Mock
    private PerfilRepository perfilRepository;
    @Mock
    private PasswordEncoder passwordEncoder;

    private AuthService authService;

    @BeforeEach
    void setUp() {
        authService = new AuthService(
                authenticationManager, jwtEncoder, usuarioRepository, perfilRepository, passwordEncoder, 3600
        );
    }

    @Test
    void registrationNormalizesEmailAndAssignsClientProfile() {
        PerfilModel cliente = new PerfilModel();
        cliente.setNome("CLIENTE");
        when(usuarioRepository.existsByEmail("cliente@example.com")).thenReturn(false);
        when(perfilRepository.findByNomeIgnoreCase("CLIENTE")).thenReturn(Optional.of(cliente));
        when(passwordEncoder.encode("senha-segura")).thenReturn("hash");
        when(usuarioRepository.save(any(UsuarioModel.class))).thenAnswer(invocation -> invocation.getArgument(0));

        authService.registrar(new RegistroRequest(
                " Cliente ", " Cliente@Example.com ", "senha-segura", "11999990000"
        ));

        ArgumentCaptor<UsuarioModel> captor = ArgumentCaptor.forClass(UsuarioModel.class);
        verify(usuarioRepository).save(captor.capture());
        UsuarioModel saved = captor.getValue();
        assertEquals("Cliente", saved.getName());
        assertEquals("cliente@example.com", saved.getEmail());
        assertEquals("hash", saved.getPassword());
        assertEquals("CLIENTE", saved.getPerfil().getNome());
        assertTrue(saved.getAtivo());
    }

    @Test
    void registrationRejectsAnExistingEmail() {
        when(usuarioRepository.existsByEmail("cliente@example.com")).thenReturn(true);

        ResponseStatusException exception = assertThrows(ResponseStatusException.class, () ->
                authService.registrar(new RegistroRequest(
                        "Cliente", "cliente@example.com", "senha-segura", null
                ))
        );

        assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());
        verify(usuarioRepository, never()).save(any());
    }

    @Test
    void passwordResetNormalizesEmailAndEncodesNewPassword() {
        UsuarioModel usuario = new UsuarioModel();
        when(usuarioRepository.findByEmailIgnoreCaseAndAtivoTrue("cliente@example.com"))
                .thenReturn(Optional.of(usuario));
        when(passwordEncoder.encode("nova-senha")).thenReturn("novo-hash");

        authService.redefinirSenha(" Cliente@Example.com ", "nova-senha");

        assertEquals("novo-hash", usuario.getPassword());
    }

    @Test
    void constructorRejectsNonPositiveTokenExpiration() {
        assertThrows(IllegalStateException.class, () ->
                new AuthService(
                        authenticationManager, jwtEncoder, usuarioRepository, perfilRepository, passwordEncoder, 0
                )
        );
    }
}
