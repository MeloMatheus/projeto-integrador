package br.com.cupcake.srv.service;

import br.com.cupcake.srv.model.PedidoModel;
import br.com.cupcake.srv.repository.PagamentoRepository;
import br.com.cupcake.srv.repository.PedidoRepository;
import br.com.cupcake.srv.repository.StatusPagamentoRepository;
import br.com.cupcake.srv.request.pagamento.CriarPagamentoRequest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PagamentoServiceTests {
    @Mock
    private PagamentoRepository pagamentoRepository;
    @Mock
    private StatusPagamentoRepository statusRepository;
    @Mock
    private PedidoRepository pedidoRepository;
    @Mock
    private PedidoService pedidoService;
    @Mock
    private UsuarioService usuarioService;
    @InjectMocks
    private PagamentoService pagamentoService;

    @Test
    void rejectsUnsupportedPaymentMethodBeforeCreatingAttempt() {
        UUID orderId = UUID.randomUUID();
        PedidoModel pedido = new PedidoModel();
        when(pedidoService.findPedido("cliente@example.com", false, orderId)).thenReturn(pedido);
        when(pedidoRepository.findByIdForUpdate(orderId)).thenReturn(Optional.of(pedido));

        ResponseStatusException exception = assertThrows(ResponseStatusException.class, () ->
                pagamentoService.criarTentativa(
                        "cliente@example.com", orderId, new CriarPagamentoRequest("DINHEIRO", "idempotency-key")
                )
        );

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        verifyNoInteractions(pagamentoRepository, statusRepository);
    }
}
