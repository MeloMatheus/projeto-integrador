package br.com.cupcake.srv.service;

import br.com.cupcake.srv.model.PerfilModel;
import br.com.cupcake.srv.model.UsuarioModel;
import br.com.cupcake.srv.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CustomUserDetailsServiceTests {
    @Mock
    private UsuarioRepository usuarioRepository;
    @InjectMocks
    private CustomUserDetailsService userDetailsService;

    @Test
    void loadsActiveUserWithNormalizedEmailAndRole() {
        PerfilModel perfil = new PerfilModel();
        perfil.setNome("ADMIN");
        UsuarioModel usuario = new UsuarioModel();
        usuario.setEmail("admin@example.com");
        usuario.setPassword("hash");
        usuario.setPerfil(perfil);
        when(usuarioRepository.findByEmailIgnoreCaseAndAtivoTrue("admin@example.com"))
                .thenReturn(Optional.of(usuario));

        var details = userDetailsService.loadUserByUsername(" Admin@Example.com ");

        assertEquals("admin@example.com", details.getUsername());
        assertEquals("hash", details.getPassword());
        assertEquals("ROLE_ADMIN", details.getAuthorities().iterator().next().getAuthority());
        verify(usuarioRepository).findByEmailIgnoreCaseAndAtivoTrue("admin@example.com");
    }

    @Test
    void rejectsUnknownOrInactiveUser() {
        when(usuarioRepository.findByEmailIgnoreCaseAndAtivoTrue("missing@example.com"))
                .thenReturn(Optional.empty());

        assertThrows(
                UsernameNotFoundException.class,
                () -> userDetailsService.loadUserByUsername("missing@example.com")
        );
    }
}
