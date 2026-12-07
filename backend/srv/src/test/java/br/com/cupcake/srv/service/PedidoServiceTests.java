package br.com.cupcake.srv.service;

import br.com.cupcake.srv.model.EnderecoModel;
import br.com.cupcake.srv.model.UsuarioModel;
import br.com.cupcake.srv.repository.CarrinhoRepository;
import br.com.cupcake.srv.repository.CupomRepository;
import br.com.cupcake.srv.repository.HistoricoStatusPedidoRepository;
import br.com.cupcake.srv.repository.ItemCarrinhoRepository;
import br.com.cupcake.srv.repository.ItemPedidoRepository;
import br.com.cupcake.srv.repository.PagamentoRepository;
import br.com.cupcake.srv.repository.PedidoRepository;
import br.com.cupcake.srv.repository.StatusPagamentoRepository;
import br.com.cupcake.srv.repository.StatusPedidoRepository;
import br.com.cupcake.srv.repository.UsoCupomRepository;
import br.com.cupcake.srv.request.pedido.CriarPedidoRequest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PedidoServiceTests {
    @Mock
    private PedidoRepository pedidoRepository;
    @Mock
    private StatusPedidoRepository statusRepository;
    @Mock
    private ItemPedidoRepository itemPedidoRepository;
    @Mock
    private PagamentoRepository pagamentoRepository;
    @Mock
    private StatusPagamentoRepository statusPagamentoRepository;
    @Mock
    private HistoricoStatusPedidoRepository historicoRepository;
    @Mock
    private CarrinhoRepository carrinhoRepository;
    @Mock
    private ItemCarrinhoRepository itemCarrinhoRepository;
    @Mock
    private CupomRepository cupomRepository;
    @Mock
    private UsoCupomRepository usoCupomRepository;
    @Mock
    private UsuarioService usuarioService;
    @Mock
    private ProdutoService produtoService;
    @Mock
    private EnderecoService enderecoService;
    @InjectMocks
    private PedidoService pedidoService;

    @Test
    void rejectsOrderWhenUserHasNoOpenCart() {
        UUID userId = UUID.randomUUID();
        UsuarioModel usuario = new UsuarioModel();
        usuario.setId(userId);
        when(usuarioService.buscarAtivoPorEmail("cliente@example.com")).thenReturn(usuario);
        when(enderecoService.buscarDoUsuario(org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.eq(userId)))
                .thenReturn(new EnderecoModel());
        when(carrinhoRepository.findOpenByUsuarioIdForUpdate(
                org.mockito.ArgumentMatchers.eq(userId),
                org.mockito.ArgumentMatchers.any()
        )).thenReturn(List.of());

        ResponseStatusException exception = assertThrows(ResponseStatusException.class, () ->
                pedidoService.criar(
                        "cliente@example.com",
                        new CriarPedidoRequest(UUID.randomUUID(), null)
                )
        );

        assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());
        verifyNoInteractions(itemCarrinhoRepository, pedidoRepository, itemPedidoRepository);
    }
}
