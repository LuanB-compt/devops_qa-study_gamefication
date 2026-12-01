package br.com.valueprojects.gamification.colaborador.dto;

/** Corpo do {@code POST /api/colaboradores}. As validações ficam no domínio. */
public record CadastrarColaboradorRequest(String matricula, String nome, String email, String cargo) {
}
