package br.com.cupcake.srv.service;

import br.com.cupcake.srv.model.UsuarioModel;
import br.com.cupcake.srv.repository.CarrinhoRepository;
import br.com.cupcake.srv.repository.ItemCarrinhoRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CarrinhoServiceTests {
    @Mock
    private CarrinhoRepository carrinhoRepository;
    @Mock
    private ItemCarrinhoRepository itemRepository;
    @Mock
    private UsuarioService usuarioService;
    @Mock
    private ProdutoService produtoService;
    @InjectMocks
    private CarrinhoService carrinhoService;

    @Test
    void rejectsAccessToAnotherUsersCartBeforeReadingCartData() {
        UsuarioModel usuario = new UsuarioModel();
        usuario.setId(UUID.randomUUID());
        when(usuarioService.buscarAtivoPorEmail("cliente@example.com")).thenReturn(usuario);

        ResponseStatusException exception = assertThrows(ResponseStatusException.class, () ->
                carrinhoService.obter("cliente@example.com", UUID.randomUUID())
        );

        assertEquals(HttpStatus.FORBIDDEN, exception.getStatusCode());
        verifyNoInteractions(carrinhoRepository, itemRepository, produtoService);
    }
}
