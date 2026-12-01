package br.com.valueprojects.gamification;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.com.valueprojects.gamification.aluno.domain.Aluno;
import br.com.valueprojects.gamification.competencia.controller.ClassificacaoController;
import br.com.valueprojects.gamification.competencia.domain.NivelCompetencia;
import br.com.valueprojects.gamification.competencia.service.ClassificacaoDeCompetenciaService;
import br.com.valueprojects.gamification.fake.FakeAlunoPort;
import br.com.valueprojects.gamification.fake.FakeClassificadorDeCompetenciaPort;
import br.com.valueprojects.gamification.shared.ApiExceptionHandler;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

/**
 * RF02: contrato HTTP do endpoint de classificação (200, 404 e 503), com MockMvc
 * standalone, sem contexto Spring, sem banco e sem o serviço Python.
 */
public class ClassificacaoControllerTest {

    private FakeAlunoPort alunos;
    private FakeClassificadorDeCompetenciaPort classificador;
    private MockMvc mvc;

    @BeforeEach
    void montar() {
        alunos = new FakeAlunoPort();
        classificador = new FakeClassificadorDeCompetenciaPort();
        ClassificacaoController controller =
                new ClassificacaoController(new ClassificacaoDeCompetenciaService(alunos, classificador));
        mvc = MockMvcBuilders.standaloneSetup(controller).setControllerAdvice(new ApiExceptionHandler()).build();
    }

    @Test
    public void deveResponder200ComAClassificacao() throws Exception {
        alunos.salvar(new Aluno("Ana"));
        classificador.responderCom(NivelCompetencia.INICIANTE);

        mvc.perform(post("/api/alunos/Ana/classificacao"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.alunoNome").value("Ana"))
                .andExpect(jsonPath("$.nivel").value("INICIANTE"))
                .andExpect(jsonPath("$.score").value(0.9))
                .andExpect(jsonPath("$.modeloVersao").value("fake"));
    }

    @Test
    public void deveResponder404ParaAlunoInexistente() throws Exception {
        mvc.perform(post("/api/alunos/Fantasma/classificacao"))
                .andExpect(status().isNotFound());
    }

    @Test
    public void deveResponder503QuandoServicoDeMlEstiverIndisponivel() throws Exception {
        alunos.salvar(new Aluno("Ana"));
        classificador.ficarIndisponivel();

        mvc.perform(post("/api/alunos/Ana/classificacao"))
                .andExpect(status().isServiceUnavailable());
    }
}
