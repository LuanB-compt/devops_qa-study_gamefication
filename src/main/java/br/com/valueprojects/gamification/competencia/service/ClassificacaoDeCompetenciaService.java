package br.com.valueprojects.gamification.competencia.service;

import br.com.valueprojects.gamification.aluno.domain.Aluno;
import br.com.valueprojects.gamification.aluno.service.AlunoPort;
import br.com.valueprojects.gamification.competencia.dto.ClassificacaoResponse;

import org.springframework.stereotype.Service;

/**
 * Caso de uso do RF02: classificar o nível de competência de um colaborador. Só
 * orquestra: carrega o aluno pela {@link AlunoPort} e pede a classificação à
 * {@link ClassificadorDeCompetenciaPort}. Nada é persistido.
 */
@Service
public class ClassificacaoDeCompetenciaService {

    private final AlunoPort alunoPort;
    private final ClassificadorDeCompetenciaPort classificador;

    public ClassificacaoDeCompetenciaService(AlunoPort alunoPort, ClassificadorDeCompetenciaPort classificador) {
        this.alunoPort = alunoPort;
        this.classificador = classificador;
    }

    public ClassificacaoResponse classificar(String alunoNome) {
        Aluno aluno = alunoPort.obter(alunoNome);
        return ClassificacaoResponse.de(classificador.classificar(aluno));
    }
}
