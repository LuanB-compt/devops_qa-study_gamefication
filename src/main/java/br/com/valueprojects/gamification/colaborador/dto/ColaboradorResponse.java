package br.com.valueprojects.gamification.colaborador.dto;

import br.com.valueprojects.gamification.colaborador.domain.Colaborador;

public record ColaboradorResponse(Long id, String matricula, String nome, String email, String cargo) {

    public static ColaboradorResponse de(Colaborador colaborador) {
        return new ColaboradorResponse(colaborador.getId(), colaborador.getMatricula(), colaborador.getNome(),
                colaborador.getEmail(), colaborador.getCargo());
    }
}
