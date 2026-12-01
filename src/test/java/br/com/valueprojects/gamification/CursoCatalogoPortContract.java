package br.com.valueprojects.gamification;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.com.valueprojects.gamification.catalogo.domain.CursoCatalogo;
import br.com.valueprojects.gamification.catalogo.service.CursoCatalogoPort;
import br.com.valueprojects.gamification.shared.RecursoDuplicadoException;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.transaction.annotation.Transactional;

/** Suíte de CONTRATO da {@link CursoCatalogoPort} (RF01): fake em memória e adapter JPA real. */
@Transactional
abstract class CursoCatalogoPortContract {

    protected abstract CursoCatalogoPort porta();

    protected void forcarLeituraDoBanco() {
        // fake: nada a fazer
    }

    @Test
    public void deveGerarIdEPersistirTodosOsCampos() {
        CursoCatalogo salvo = porta().salvar(CursoCatalogo.novo("JAVA-01", "Java Básico", "Introdução", 40));
        forcarLeituraDoBanco();

        assertNotNull(salvo.getId());
        CursoCatalogo lido = porta().buscarPorId(salvo.getId()).orElseThrow();
        assertEquals("JAVA-01", lido.getCodigo());
        assertEquals("Java Básico", lido.getTitulo());
        assertEquals("Introdução", lido.getDescricao());
        assertEquals(40, lido.getCargaHoraria());
    }

    @Test
    public void devePersistirDescricaoAusenteComoNula() {
        CursoCatalogo salvo = porta().salvar(CursoCatalogo.novo("PY-01", "Python", null, 20));
        forcarLeituraDoBanco();

        assertNull(porta().buscarPorId(salvo.getId()).orElseThrow().getDescricao());
    }

    @Test
    public void deveDevolverVazioParaIdInexistente() {
        assertTrue(porta().buscarPorId(999_999L).isEmpty());
    }

    @Test
    public void deveInformarSeOCodigoExiste() {
        porta().salvar(CursoCatalogo.novo("SQL-01", "SQL", null, 10));
        forcarLeituraDoBanco();

        assertTrue(porta().existeCodigo("SQL-01"));
        assertFalse(porta().existeCodigo("SQL-99"));
    }

    @Test
    public void deveListarNaOrdemDeCadastro() {
        porta().salvar(CursoCatalogo.novo("A-1", "Primeiro", null, 1));
        porta().salvar(CursoCatalogo.novo("B-2", "Segundo", null, 2));
        forcarLeituraDoBanco();

        List<CursoCatalogo> todos = porta().listar();
        assertEquals(2, todos.size());
        assertEquals("A-1", todos.get(0).getCodigo());
        assertEquals("B-2", todos.get(1).getCodigo());
    }

    @Test
    public void deveReprovarCodigoRepetidoComExcecaoDeNegocio() {
        porta().salvar(CursoCatalogo.novo("DOCKER", "Docker", null, 8));
        forcarLeituraDoBanco();

        assertThrows(RecursoDuplicadoException.class,
                () -> porta().salvar(CursoCatalogo.novo("DOCKER", "Outro", null, 8)));
    }
}
