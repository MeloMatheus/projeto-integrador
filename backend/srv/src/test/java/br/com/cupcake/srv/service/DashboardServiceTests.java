package br.com.cupcake.srv.service;

import br.com.cupcake.srv.repository.CupomRepository;
import br.com.cupcake.srv.repository.PagamentoRepository;
import br.com.cupcake.srv.repository.PedidoRepository;
import br.com.cupcake.srv.repository.ProdutoRepository;
import br.com.cupcake.srv.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verifyNoInteractions;

@ExtendWith(MockitoExtension.class)
class DashboardServiceTests {
    @Mock
    private UsuarioRepository usuarioRepository;
    @Mock
    private ProdutoRepository produtoRepository;
    @Mock
    private CupomRepository cupomRepository;
    @Mock
    private PedidoRepository pedidoRepository;
    @Mock
    private PagamentoRepository pagamentoRepository;
    @InjectMocks
    private DashboardService dashboardService;

    @Test
    void rejectsUnknownReportingPeriodBeforeQueryingRepositories() {
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> dashboardService.carregar("ONTEM", null, null)
        );

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        verifyNoInteractions(
                usuarioRepository, produtoRepository, cupomRepository, pedidoRepository, pagamentoRepository
        );
    }
}
