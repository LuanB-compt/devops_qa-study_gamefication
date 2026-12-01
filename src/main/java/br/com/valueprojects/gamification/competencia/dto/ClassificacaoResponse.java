package br.com.valueprojects.gamification.competencia.dto;

import br.com.valueprojects.gamification.competencia.domain.ClassificacaoDeCompetencia;

public record ClassificacaoResponse(String alunoNome, String nivel, double score, String modeloVersao) {

    public static ClassificacaoResponse de(ClassificacaoDeCompetencia classificacao) {
        return new ClassificacaoResponse(classificacao.colaborador(), classificacao.nivel().name(),
                classificacao.score(), classificacao.modeloVersao());
    }
}
