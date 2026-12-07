package br.com.cupcake.srv.service;

import br.com.cupcake.srv.repository.CupomRepository;
import br.com.cupcake.srv.repository.TipoDescontoRepository;
import br.com.cupcake.srv.request.cupom.CupomRequest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verifyNoInteractions;

@ExtendWith(MockitoExtension.class)
class CupomServiceTests {
    @Mock
    private CupomRepository cupomRepository;
    @Mock
    private TipoDescontoRepository tipoDescontoRepository;
    @InjectMocks
    private CupomService cupomService;

    @Test
    void rejectsPercentDiscountAboveOneHundredBeforePersistence() {
        CupomRequest request = new CupomRequest(
                "DOCE", null, "PERCENTUAL", new BigDecimal("100.01"),
                LocalDateTime.parse("2026-01-01T00:00:00"),
                LocalDateTime.parse("2027-01-01T00:00:00"),
                null, BigDecimal.ZERO, true
        );

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class, () -> cupomService.criar(request)
        );

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        verifyNoInteractions(cupomRepository, tipoDescontoRepository);
    }
}
