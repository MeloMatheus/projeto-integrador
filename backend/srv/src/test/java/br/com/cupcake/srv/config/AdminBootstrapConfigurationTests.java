package br.com.cupcake.srv.config;

import br.com.cupcake.srv.model.PerfilModel;
import br.com.cupcake.srv.model.UsuarioModel;
import br.com.cupcake.srv.repository.PerfilRepository;
import br.com.cupcake.srv.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AdminBootstrapConfigurationTests {
    private final AdminBootstrapConfiguration configuration = new AdminBootstrapConfiguration();
    private final UsuarioRepository usuarioRepository = mock(UsuarioRepository.class);
    private final PerfilRepository perfilRepository = mock(PerfilRepository.class);
    private final PasswordEncoder passwordEncoder = mock(PasswordEncoder.class);

    @Test
    void doesNothingWhenCredentialsAreNotConfigured() throws Exception {
        CommandLineRunner runner = runner("", "");

        runner.run();

        verify(usuarioRepository, never()).save(any());
        verify(perfilRepository, never()).findByNomeIgnoreCase("ADMIN");
    }

    @Test
    void rejectsConfigurationWithOnlyOneCredential() {
        CommandLineRunner runner = runner("admin@example.com", "");

        assertThrows(IllegalStateException.class, runner::run);
    }

    @Test
    void provisionsNewAdminWithNormalizedEmailAndEncodedPassword() throws Exception {
        PerfilModel adminProfile = new PerfilModel();
        adminProfile.setNome("ADMIN");
        when(usuarioRepository.findByEmailIgnoreCase("admin@example.com")).thenReturn(Optional.empty());
        when(perfilRepository.findByNomeIgnoreCase("ADMIN")).thenReturn(Optional.of(adminProfile));
        when(passwordEncoder.encode("long-enough-password")).thenReturn("password-hash");

        runner(" Admin@Example.com ", "long-enough-password").run();

        var captor = org.mockito.ArgumentCaptor.forClass(UsuarioModel.class);
        verify(usuarioRepository).save(captor.capture());
        assertEquals("admin@example.com", captor.getValue().getEmail());
        assertEquals("password-hash", captor.getValue().getPassword());
        assertEquals("ADMIN", captor.getValue().getPerfil().getNome());
        assertEquals("Administrador", captor.getValue().getName());
    }

    private CommandLineRunner runner(String email, String password) {
        return configuration.bootstrapAdmin(
                usuarioRepository, perfilRepository, passwordEncoder, email, password
        );
    }
}
