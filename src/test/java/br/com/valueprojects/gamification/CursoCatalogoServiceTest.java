package br.com.valueprojects.gamification;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.com.valueprojects.gamification.catalogo.dto.CursoCatalogoResponse;
import br.com.valueprojects.gamification.catalogo.service.CursoCatalogoService;
import br.com.valueprojects.gamification.fake.FakeCursoCatalogoPort;
import br.com.valueprojects.gamification.shared.RecursoDuplicadoException;
import br.com.valueprojects.gamification.shared.RecursoNaoEncontradoException;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** RF01: casos de uso de cadastro e consulta do catálogo de cursos, sem Spring e sem banco (fake). */
public class CursoCatalogoServiceTest {

    private FakeCursoCatalogoPort cursos;
    private CursoCatalogoService service;

    @BeforeEach
    void montar() {
        cursos = new FakeCursoCatalogoPort();
        service = new CursoCatalogoService(cursos);
    }

    @Test
    public void deveCadastrarCursoEDevolverComId() {
        CursoCatalogoResponse resposta = service.cadastrar("java-01", "Java", "Introdução", 40);

        assertNotNull(resposta.id());
        assertEquals("JAVA-01", resposta.codigo());
        assertEquals("Java", resposta.titulo());
        assertEquals("Introdução", resposta.descricao());
        assertEquals(40, resposta.cargaHoraria());
        assertEquals(1, cursos.quantidade());
    }

    @Test
    public void naoDeveCadastrarCodigoRepetidoIgnorandoMaiusculas() {
        // Given
        service.cadastrar("JAVA-01", "Java", null, 40);

        // When / Then (o domínio normaliza o código antes da checagem)
        RecursoDuplicadoException erro = assertThrows(RecursoDuplicadoException.class,
                () -> service.cadastrar("java-01", "Outro", null, 10));
        assertTrue(erro.getMessage().contains("JAVA-01"));
        assertEquals(1, cursos.quantidade());
    }

    @Test
    public void dadosInvalidosNaoDevemChegarAPersistencia() {
        assertThrows(IllegalArgumentException.class, () -> service.cadastrar("JAVA-01", "Java", null, 0));
        assertEquals(0, cursos.quantidade());
    }

    @Test
    public void deveListarTodosNaOrdemDeCadastro() {
        service.cadastrar("A-1", "Primeiro", null, 1);
        service.cadastrar("B-2", "Segundo", null, 2);

        assertEquals(List.of("A-1", "B-2"), service.listar().stream().map(CursoCatalogoResponse::codigo).toList());
    }

    @Test
    public void deveBuscarPorId() {
        CursoCatalogoResponse criado = service.cadastrar("JAVA-01", "Java", null, 40);

        assertEquals(criado, service.buscarPorId(criado.id()));
    }

    @Test
    public void idInexistenteDeveLancarRecursoNaoEncontrado() {
        assertThrows(RecursoNaoEncontradoException.class, () -> service.buscarPorId(42L));
    }
}
