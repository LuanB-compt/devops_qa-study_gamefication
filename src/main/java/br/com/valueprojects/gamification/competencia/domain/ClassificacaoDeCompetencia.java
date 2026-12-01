package br.com.valueprojects.gamification.competencia.domain;

/**
 * Resultado da classificação de competência de um colaborador (RF02).
 *
 * @param colaborador  nome do aluno/colaborador classificado
 * @param nivel        classe prevista pelo modelo
 * @param score        confiança do modelo, entre 0 e 1
 * @param modeloVersao versão do modelo que respondeu (rastreabilidade)
 */
public record ClassificacaoDeCompetencia(String colaborador, NivelCompetencia nivel, double score,
        String modeloVersao) {

    public ClassificacaoDeCompetencia {
        if (nivel == null) {
            throw new IllegalArgumentException("Nível de competência obrigatório");
        }
        if (score < 0 || score > 1) {
            throw new IllegalArgumentException("Score fora do intervalo [0, 1]: " + score);
        }
    }
}
