package br.com.valueprojects.gamification.fake;

import br.com.valueprojects.gamification.aluno.domain.Aluno;
import br.com.valueprojects.gamification.competencia.domain.ClassificacaoDeCompetencia;
import br.com.valueprojects.gamification.competencia.domain.NivelCompetencia;
import br.com.valueprojects.gamification.competencia.service.ClassificadorDeCompetenciaPort;
import br.com.valueprojects.gamification.shared.ServicoExternoIndisponivelException;

/**
 * Classificador em memória: devolve sempre o nível configurado e guarda o último
 * aluno recebido. Pode simular o serviço de ML fora do ar.
 */
public class FakeClassificadorDeCompetenciaPort implements ClassificadorDeCompetenciaPort {

    private NivelCompetencia nivel = NivelCompetencia.INTERMEDIARIO;
    private boolean indisponivel;
    private Aluno ultimoAluno;

    @Override
    public ClassificacaoDeCompetencia classificar(Aluno aluno) {
        ultimoAluno = aluno;
        if (indisponivel) {
            throw new ServicoExternoIndisponivelException("Serviço de classificação indisponível");
        }
        return new ClassificacaoDeCompetencia(aluno.getNome(), nivel, 0.9, "fake");
    }

    public void responderCom(NivelCompetencia nivel) {
        this.nivel = nivel;
    }

    public void ficarIndisponivel() {
        this.indisponivel = true;
    }

    public Aluno ultimoAluno() {
        return ultimoAluno;
    }
}
