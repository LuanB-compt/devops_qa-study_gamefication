package br.com.valueprojects.gamification.competencia.service;

import br.com.valueprojects.gamification.aluno.domain.Aluno;
import br.com.valueprojects.gamification.competencia.domain.ClassificacaoDeCompetencia;

/**
 * Porta para o classificador de competência (RF02), em termos de domínio. O adapter
 * atual chama o serviço Python por REST; o caso de uso não sabe disso.
 */
public interface ClassificadorDeCompetenciaPort {

    /**
     * @throws br.com.valueprojects.gamification.shared.ServicoExternoIndisponivelException
     *         se o classificador não responder ou responder fora do contrato
     */
    ClassificacaoDeCompetencia classificar(Aluno aluno);
}
