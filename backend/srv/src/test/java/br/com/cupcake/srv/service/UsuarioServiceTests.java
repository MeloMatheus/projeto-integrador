package br.com.cupcake.srv.service;

import br.com.cupcake.srv.model.PerfilModel;
import br.com.cupcake.srv.model.UsuarioModel;
import br.com.cupcake.srv.repository.PerfilRepository;
import br.com.cupcake.srv.repository.UsuarioRepository;
import br.com.cupcake.srv.request.UsuarioRequest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UsuarioServiceTests {
    @Mock
    private UsuarioRepository usuarioRepository;
    @Mock
    private PerfilRepository perfilRepository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @InjectMocks
    private UsuarioService usuarioService;

    @Test
    void createsUserWithNormalizedEmailAndDefaultClientProfile() {
        PerfilModel cliente = new PerfilModel();
        cliente.setNome("CLIENTE");
        when(usuarioRepository.existsByEmail("novo@example.com")).thenReturn(false);
        when(perfilRepository.findByNomeIgnoreCase("CLIENTE")).thenReturn(Optional.of(cliente));
        when(passwordEncoder.encode("senha-segura")).thenReturn("hash");
        when(usuarioRepository.save(any(UsuarioModel.class))).thenAnswer(invocation -> invocation.getArgument(0));

        usuarioService.criarUsuario(new UsuarioRequest(
                " Novo Cliente ", " Novo@Example.com ", "senha-segura", null, null, null
        ));

        ArgumentCaptor<UsuarioModel> captor = ArgumentCaptor.forClass(UsuarioModel.class);
        verify(usuarioRepository).save(captor.capture());
        assertEquals("Novo Cliente", captor.getValue().getName());
        assertEquals("novo@example.com", captor.getValue().getEmail());
        assertEquals("hash", captor.getValue().getPassword());
        assertEquals("CLIENTE", captor.getValue().getPerfil().getNome());
    }

    @Test
    void rejectsCreatingDuplicateEmail() {
        when(usuarioRepository.existsByEmail("existente@example.com")).thenReturn(true);

        ResponseStatusException exception = assertThrows(ResponseStatusException.class, () ->
                usuarioService.criarUsuario(new UsuarioRequest(
                        "Cliente", "existente@example.com", "senha-segura", null, null, null
                ))
        );

        assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());
    }
}
