package br.com.valueprojects.gamification;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.com.valueprojects.gamification.colaborador.dto.ColaboradorResponse;
import br.com.valueprojects.gamification.colaborador.service.ColaboradorService;
import br.com.valueprojects.gamification.fake.FakeColaboradorPort;
import br.com.valueprojects.gamification.shared.RecursoDuplicadoException;
import br.com.valueprojects.gamification.shared.RecursoNaoEncontradoException;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** RF01: casos de uso de cadastro e consulta de colaboradores, sem Spring e sem banco (fake). */
public class ColaboradorServiceTest {

    private FakeColaboradorPort colaboradores;
    private ColaboradorService service;

    @BeforeEach
    void montar() {
        colaboradores = new FakeColaboradorPort();
        service = new ColaboradorService(colaboradores);
    }

    @Test
    public void deveCadastrarColaboradorEDevolverComId() {
        // When
        ColaboradorResponse resposta = service.cadastrar("M-001", "Ana", "Ana@Empresa.com", "Analista");

        // Then
        assertNotNull(resposta.id());
        assertEquals("M-001", resposta.matricula());
        assertEquals("ana@empresa.com", resposta.email());
        assertEquals("Analista", resposta.cargo());
        assertEquals(1, colaboradores.quantidade());
    }

    @Test
    public void naoDeveCadastrarMatriculaRepetidaMesmoComEspacos() {
        // Given
        service.cadastrar("M-001", "Ana", "ana@empresa.com", null);

        // When / Then (a checagem usa a matrícula já normalizada pelo domínio)
        RecursoDuplicadoException erro = assertThrows(RecursoDuplicadoException.class,
                () -> service.cadastrar(" M-001 ", "Outra", "outra@empresa.com", null));
        assertTrue(erro.getMessage().contains("M-001"));
        assertEquals(1, colaboradores.quantidade());
    }

    @Test
    public void dadosInvalidosNaoDevemChegarAPersistencia() {
        assertThrows(IllegalArgumentException.class, () -> service.cadastrar("M-001", "Ana", "invalido", null));
        assertEquals(0, colaboradores.quantidade());
    }

    @Test
    public void deveListarTodosNaOrdemDeCadastro() {
        service.cadastrar("M-001", "Ana", "ana@empresa.com", null);
        service.cadastrar("M-002", "Bia", "bia@empresa.com", null);

        List<ColaboradorResponse> todos = service.listar();

        assertEquals(List.of("M-001", "M-002"), todos.stream().map(ColaboradorResponse::matricula).toList());
    }

    @Test
    public void listaVaziaQuandoNaoHaColaboradores() {
        assertTrue(service.listar().isEmpty());
    }

    @Test
    public void deveBuscarPorId() {
        ColaboradorResponse criado = service.cadastrar("M-001", "Ana", "ana@empresa.com", null);

        assertEquals(criado, service.buscarPorId(criado.id()));
    }

    @Test
    public void idInexistenteDeveLancarRecursoNaoEncontrado() {
        assertThrows(RecursoNaoEncontradoException.class, () -> service.buscarPorId(42L));
    }
}
