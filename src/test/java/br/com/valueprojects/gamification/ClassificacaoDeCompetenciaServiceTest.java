package br.com.valueprojects.gamification;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import br.com.valueprojects.gamification.aluno.domain.Aluno;
import br.com.valueprojects.gamification.competencia.domain.ClassificacaoDeCompetencia;
import br.com.valueprojects.gamification.competencia.domain.NivelCompetencia;
import br.com.valueprojects.gamification.competencia.dto.ClassificacaoResponse;
import br.com.valueprojects.gamification.competencia.service.ClassificacaoDeCompetenciaService;
import br.com.valueprojects.gamification.fake.FakeAlunoPort;
import br.com.valueprojects.gamification.fake.FakeClassificadorDeCompetenciaPort;
import br.com.valueprojects.gamification.shared.RecursoNaoEncontradoException;
import br.com.valueprojects.gamification.shared.ServicoExternoIndisponivelException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * RF02: o caso de uso de classificação roda sem Spring, sem banco e sem o serviço
 * Python (classificador trocado por um fake).
 */
public class ClassificacaoDeCompetenciaServiceTest {

    private FakeAlunoPort alunos;
    private FakeClassificadorDeCompetenciaPort classificador;
    private ClassificacaoDeCompetenciaService service;

    @BeforeEach
    void montar() {
        alunos = new FakeAlunoPort();
        classificador = new FakeClassificadorDeCompetenciaPort();
        service = new ClassificacaoDeCompetenciaService(alunos, classificador);
    }

    @Test
    public void deveClassificarAlunoExistente() {
        // Given
        alunos.salvar(new Aluno("Ana", 5, 0, Aluno.Plano.BASICO));
        classificador.responderCom(NivelCompetencia.AVANCADO);

        // When
        ClassificacaoResponse resposta = service.classificar("Ana");

        // Then
        assertEquals("Ana", resposta.alunoNome());
        assertEquals("AVANCADO", resposta.nivel());
        assertEquals(0.9, resposta.score());
        assertEquals("fake", resposta.modeloVersao());
    }

    @Test
    public void deveEnviarAoClassificadorOEstadoAtualDoAluno() {
        alunos.salvar(new Aluno("Ana", 12, 3, Aluno.Plano.PREMIUM));

        service.classificar("Ana");

        assertEquals(12, classificador.ultimoAluno().getCursosConcluidos());
        assertEquals(Aluno.Plano.PREMIUM, classificador.ultimoAluno().getPlano());
    }

    @Test
    public void alunoInexistenteNaoDeveChamarOClassificador() {
        assertThrows(RecursoNaoEncontradoException.class, () -> service.classificar("Fantasma"));
        assertNull(classificador.ultimoAluno());
    }

    @Test
    public void devePropagarIndisponibilidadeDoServicoDeMl() {
        alunos.salvar(new Aluno("Ana"));
        classificador.ficarIndisponivel();

        assertThrows(ServicoExternoIndisponivelException.class, () -> service.classificar("Ana"));
    }

    @Test
    public void dominioDeveRejeitarScoreForaDoIntervaloENivelNulo() {
        assertThrows(IllegalArgumentException.class,
                () -> new ClassificacaoDeCompetencia("Ana", NivelCompetencia.INICIANTE, 1.5, "v1"));
        assertThrows(IllegalArgumentException.class,
                () -> new ClassificacaoDeCompetencia("Ana", NivelCompetencia.INICIANTE, -0.1, "v1"));
        assertThrows(IllegalArgumentException.class,
                () -> new ClassificacaoDeCompetencia("Ana", null, 0.5, "v1"));
    }
}
