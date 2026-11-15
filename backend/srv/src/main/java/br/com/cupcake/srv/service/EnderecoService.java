package br.com.cupcake.srv.service;

import br.com.cupcake.srv.model.EnderecoModel;
import br.com.cupcake.srv.model.UsuarioModel;
import br.com.cupcake.srv.repository.EnderecoRepository;
import br.com.cupcake.srv.request.endereco.EnderecoRequest;
import br.com.cupcake.srv.response.endereco.EnderecoCepResponse;
import br.com.cupcake.srv.response.endereco.EnderecoResponse;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
public class EnderecoService {
    private final EnderecoRepository enderecoRepository;
    private final UsuarioService usuarioService;
    private final RestClient restClient;

    public EnderecoService(
            EnderecoRepository enderecoRepository,
            UsuarioService usuarioService,
            RestClient.Builder restClientBuilder
    ) {
        this.enderecoRepository = enderecoRepository;
        this.usuarioService = usuarioService;
        this.restClient = restClientBuilder.baseUrl("https://viacep.com.br").build();
    }

    public EnderecoCepResponse buscarPorCep(String cep) {
        ViaCepResponse response;
        try {
            response = restClient.get()
                    .uri("/ws/{cep}/json/", cep)
                    .retrieve()
                    .body(ViaCepResponse.class);
        } catch (RestClientException exception) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY, "Não foi possível consultar o serviço ViaCEP.", exception
            );
        }

        if (response == null) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "O serviço ViaCEP retornou uma resposta vazia.");
        }
        if (Boolean.TRUE.equals(response.erro())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "CEP não encontrado.");
        }

        return new EnderecoCepResponse(
                response.cep(),
                response.logradouro(),
                response.complemento(),
                response.unidade(),
                response.bairro(),
                response.localidade(),
                response.uf(),
                response.estado(),
                response.regiao(),
                response.ibge(),
                response.gia(),
                response.ddd(),
                response.siafi()
        );
    }

    @Transactional(readOnly = true)
    public List<EnderecoResponse> listar(String email, UUID usuarioId) {
        UsuarioModel usuario = usuarioService.buscarAtivoPorEmail(email);
        if (!usuario.getId().equals(usuarioId)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "Não é permitido acessar dados de outro usuário."
            );
        }
        return enderecoRepository.findByUsuarioIdOrderByPrincipalDescCriadoEmDesc(usuario.getId())
                .stream().map(EnderecoResponse::from).toList();
    }

    @Transactional
    public EnderecoResponse criar(String email, EnderecoRequest request) {
        UsuarioModel usuario = usuarioService.buscarAtivoPorEmail(email);
        EnderecoModel endereco = new EnderecoModel();
        endereco.setUsuario(usuario);
        endereco.setIdentificacao(request.identificacao());
        endereco.setDestinatario(request.destinatario().trim());
        endereco.setCep(request.cep().trim());
        endereco.setLogradouro(request.logradouro().trim());
        endereco.setNumero(request.numero().trim());
        endereco.setComplemento(request.complemento());
        endereco.setBairro(request.bairro().trim());
        endereco.setCidade(request.cidade().trim());
        endereco.setUf(request.uf().toUpperCase(Locale.ROOT));
        endereco.setReferencia(request.referencia());
        endereco.setPrincipal(request.principal());
        return EnderecoResponse.from(enderecoRepository.save(endereco));
    }

    @Transactional(readOnly = true)
    public EnderecoModel buscarDoUsuario(UUID id, UUID usuarioId) {
        return enderecoRepository.findByIdAndUsuarioId(id, usuarioId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Endereço não encontrado."));
    }

    private record ViaCepResponse(
            String cep,
            String logradouro,
            String complemento,
            String unidade,
            String bairro,
            String localidade,
            String uf,
            String estado,
            String regiao,
            String ibge,
            String gia,
            String ddd,
            String siafi,
            Boolean erro
    ) {
    }
}
