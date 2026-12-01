package br.com.valueprojects.gamification;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.content;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.jsonPath;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import br.com.valueprojects.gamification.aluno.domain.Aluno;
import br.com.valueprojects.gamification.competencia.adapter.ClassificadorMlRestAdapter;
import br.com.valueprojects.gamification.competencia.domain.ClassificacaoDeCompetencia;
import br.com.valueprojects.gamification.competencia.domain.NivelCompetencia;
import br.com.valueprojects.gamification.shared.ServicoExternoIndisponivelException;
import java.net.SocketTimeoutException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

/**
 * RF02: adapter REST testado com o HTTP simulado ({@link MockRestServiceServer}).
 * Não depende do container Python, então roda na pipeline como qualquer teste unitário.
 */
public class ClassificadorMlRestAdapterTest {

    private static final String URL = "http://ml-service:8000/api/v1/classificacoes";

    private MockRestServiceServer servidor;
    private ClassificadorMlRestAdapter adapter;

    @BeforeEach
    void montar() {
        RestClient.Builder builder = RestClient.builder().baseUrl("http://ml-service:8000");
        servidor = MockRestServiceServer.bindTo(builder).build();
        adapter = new ClassificadorMlRestAdapter(builder.build());
    }

    @Test
    public void deveEnviarOContratoEConverterARespostaDoServicoPython() {
        // Given
        servidor.expect(requestTo(URL))
                .andExpect(method(HttpMethod.POST))
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.colaboradorId").value("Ana"))
                .andExpect(jsonPath("$.cursosConcluidos").value(12))
                .andExpect(jsonPath("$.premium").value(true))
                .andRespond(withSuccess("""
                        {"colaboradorId":"Ana","nivel":"ESPECIALISTA","score":0.87,"modeloVersao":"mock-random-1.0"}
                        """, MediaType.APPLICATION_JSON));

        // When
        ClassificacaoDeCompetencia resultado = adapter.classificar(new Aluno("Ana", 12, 3, Aluno.Plano.PREMIUM));

        // Then
        assertEquals("Ana", resultado.colaborador());
        assertEquals(NivelCompetencia.ESPECIALISTA, resultado.nivel());
        assertEquals(0.87, resultado.score());
        assertEquals("mock-random-1.0", resultado.modeloVersao());
        servidor.verify();
    }

    @Test
    public void erro5xxDoServicoPythonViraServicoIndisponivel() {
        servidor.expect(requestTo(URL)).andRespond(withServerError());

        assertThrows(ServicoExternoIndisponivelException.class, () -> adapter.classificar(new Aluno("Ana")));
    }

    @Test
    public void erro422DoServicoPythonViraServicoIndisponivel() {
        servidor.expect(requestTo(URL)).andRespond(withStatus(HttpStatus.UNPROCESSABLE_ENTITY));

        assertThrows(ServicoExternoIndisponivelException.class, () -> adapter.classificar(new Aluno("Ana")));
    }

    @Test
    public void timeoutDoServicoPythonViraServicoIndisponivel() {
        servidor.expect(requestTo(URL)).andRespond(request -> {
            throw new SocketTimeoutException("Read timed out");
        });

        assertThrows(ServicoExternoIndisponivelException.class, () -> adapter.classificar(new Aluno("Ana")));
    }

    @Test
    public void nivelForaDoContratoViraServicoIndisponivel() {
        servidor.expect(requestTo(URL)).andRespond(withSuccess("""
                {"colaboradorId":"Ana","nivel":"GURU","score":0.9,"modeloVersao":"v2"}
                """, MediaType.APPLICATION_JSON));

        assertThrows(ServicoExternoIndisponivelException.class, () -> adapter.classificar(new Aluno("Ana")));
    }

    @Test
    public void respostaSemCorpoViraServicoIndisponivel() {
        servidor.expect(requestTo(URL)).andRespond(withSuccess());

        assertThrows(ServicoExternoIndisponivelException.class, () -> adapter.classificar(new Aluno("Ana")));
    }
}
