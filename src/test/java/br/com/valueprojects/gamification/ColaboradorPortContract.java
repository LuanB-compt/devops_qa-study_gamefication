package br.com.valueprojects.gamification;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.com.valueprojects.gamification.colaborador.domain.Colaborador;
import br.com.valueprojects.gamification.colaborador.service.ColaboradorPort;
import br.com.valueprojects.gamification.shared.RecursoDuplicadoException;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.transaction.annotation.Transactional;

/**
 * Suíte de CONTRATO da {@link ColaboradorPort} (RF01), executada contra o fake em memória e
 * contra o adapter JPA real. Se o fake divergir do banco, um dos dois reprova (ADR-002).
 */
@Transactional
abstract class ColaboradorPortContract {

    protected abstract ColaboradorPort porta();

    /** O adapter JPA limpa o cache de 1º nível para provar que leu do banco. */
    protected void forcarLeituraDoBanco() {
        // fake: nada a fazer
    }

    @Test
    public void deveGerarIdEPersistirTodosOsCampos() {
        // Given / When
        Colaborador salvo = porta().salvar(Colaborador.novo("M-001", "Ana Souza", "ana@empresa.com", "Analista"));
        forcarLeituraDoBanco();

        // Then
        assertNotNull(salvo.getId());
        Colaborador lido = porta().buscarPorId(salvo.getId()).orElseThrow();
        assertEquals("M-001", lido.getMatricula());
        assertEquals("Ana Souza", lido.getNome());
        assertEquals("ana@empresa.com", lido.getEmail());
        assertEquals("Analista", lido.getCargo());
    }

    @Test
    public void devePersistirCargoAusenteComoNulo() {
        Colaborador salvo = porta().salvar(Colaborador.novo("M-002", "Bia", "bia@empresa.com", null));
        forcarLeituraDoBanco();

        assertNull(porta().buscarPorId(salvo.getId()).orElseThrow().getCargo());
    }

    @Test
    public void deveDevolverVazioParaIdInexistente() {
        assertTrue(porta().buscarPorId(999_999L).isEmpty());
    }

    @Test
    public void deveInformarSeAMatriculaExiste() {
        porta().salvar(Colaborador.novo("M-003", "Caio", "caio@empresa.com", null));
        forcarLeituraDoBanco();

        assertTrue(porta().existeMatricula("M-003"));
        assertFalse(porta().existeMatricula("M-404"));
    }

    @Test
    public void deveListarNaOrdemDeCadastro() {
        porta().salvar(Colaborador.novo("M-010", "Duda", "duda@empresa.com", null));
        porta().salvar(Colaborador.novo("M-011", "Edu", "edu@empresa.com", null));
        forcarLeituraDoBanco();

        List<Colaborador> todos = porta().listar();
        assertEquals(2, todos.size());
        assertEquals("M-010", todos.get(0).getMatricula());
        assertEquals("M-011", todos.get(1).getMatricula());
    }

    @Test
    public void deveReprovarMatriculaRepetidaComExcecaoDeNegocio() {
        porta().salvar(Colaborador.novo("M-020", "Fabi", "fabi@empresa.com", null));
        forcarLeituraDoBanco();

        assertThrows(RecursoDuplicadoException.class,
                () -> porta().salvar(Colaborador.novo("M-020", "Outra", "outra@empresa.com", null)));
    }
}
