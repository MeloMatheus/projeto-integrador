package br.com.cupcake.srv.service;

import br.com.cupcake.srv.model.UsuarioModel;
import br.com.cupcake.srv.repository.EnderecoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EnderecoServiceTests {
    @Mock
    private EnderecoRepository enderecoRepository;
    @Mock
    private UsuarioService usuarioService;
    private EnderecoService enderecoService;

    @BeforeEach
    void setUp() {
        enderecoService = new EnderecoService(enderecoRepository, usuarioService, RestClient.builder());
    }

    @Test
    void rejectsListingAnotherUsersAddresses() {
        UsuarioModel usuario = new UsuarioModel();
        usuario.setId(UUID.randomUUID());
        when(usuarioService.buscarAtivoPorEmail("cliente@example.com")).thenReturn(usuario);

        ResponseStatusException exception = assertThrows(ResponseStatusException.class, () ->
                enderecoService.listar("cliente@example.com", UUID.randomUUID())
        );

        assertEquals(HttpStatus.FORBIDDEN, exception.getStatusCode());
        verifyNoInteractions(enderecoRepository);
    }
}
