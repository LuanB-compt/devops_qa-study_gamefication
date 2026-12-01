package br.com.valueprojects.gamification.competencia.adapter;

import br.com.valueprojects.gamification.aluno.domain.Aluno;
import br.com.valueprojects.gamification.competencia.domain.ClassificacaoDeCompetencia;
import br.com.valueprojects.gamification.competencia.domain.NivelCompetencia;
import br.com.valueprojects.gamification.competencia.service.ClassificadorDeCompetenciaPort;
import br.com.valueprojects.gamification.shared.ServicoExternoIndisponivelException;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

/**
 * Adapter REST da {@link ClassificadorDeCompetenciaPort}: chama
 * {@code POST /api/v1/classificacoes} no serviço Python (FastAPI).
 *
 * <p>Qualquer falha (conexão, timeout, HTTP 4xx/5xx, corpo vazio ou fora do contrato)
 * vira {@link ServicoExternoIndisponivelException}, tratada como HTTP 503 pela API.
 */
@Component
public class ClassificadorMlRestAdapter implements ClassificadorDeCompetenciaPort {

    static final String CAMINHO = "/api/v1/classificacoes";

    private final RestClient restClient;

    public ClassificadorMlRestAdapter(@Qualifier("mlRestClient") RestClient restClient) {
        this.restClient = restClient;
    }

    @Override
    public ClassificacaoDeCompetencia classificar(Aluno aluno) {
        try {
            ClassificacaoMlResponse resposta = restClient.post()
                    .uri(CAMINHO)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(new ClassificacaoMlRequest(aluno.getNome(), aluno.getCursosConcluidos(),
                            aluno.getPlano() == Aluno.Plano.PREMIUM))
                    .retrieve()
                    .body(ClassificacaoMlResponse.class);
            if (resposta == null || resposta.nivel() == null) {
                throw new ServicoExternoIndisponivelException("Serviço de classificação devolveu resposta vazia");
            }
            return new ClassificacaoDeCompetencia(aluno.getNome(), NivelCompetencia.valueOf(resposta.nivel()),
                    resposta.score(), resposta.modeloVersao());
        } catch (RestClientException | IllegalArgumentException ex) {
            throw new ServicoExternoIndisponivelException("Serviço de classificação indisponível: " + ex.getMessage(), ex);
        }
    }

    /** Corpo enviado ao serviço Python (contrato REST, camelCase). */
    public record ClassificacaoMlRequest(String colaboradorId, int cursosConcluidos, boolean premium) {
    }

    /** Corpo devolvido pelo serviço Python. */
    public record ClassificacaoMlResponse(String colaboradorId, String nivel, double score, String modeloVersao) {
    }
}
