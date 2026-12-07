package br.com.cupcake.srv.service;

import br.com.cupcake.srv.model.ProdutoModel;
import br.com.cupcake.srv.repository.ProdutoRepository;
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
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProdutoServiceTests {
    @Mock
    private ProdutoRepository produtoRepository;
    @InjectMocks
    private ProdutoService produtoService;

    @Test
    void unavailableProductCannotBeFetchedFromPublicCatalog() {
        UUID id = UUID.randomUUID();
        ProdutoModel produto = new ProdutoModel();
        produto.setDisponivel(false);
        when(produtoRepository.findById(id)).thenReturn(Optional.of(produto));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class, () -> produtoService.buscar(id)
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
    }
}
