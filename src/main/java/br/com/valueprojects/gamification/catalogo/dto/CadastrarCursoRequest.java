package br.com.valueprojects.gamification.catalogo.dto;

/**
 * Corpo do {@code POST /api/catalogo/cursos}. {@code cargaHoraria} é {@code Integer} para que a
 * ausência do campo chegue ao domínio como {@code null} (400), e não como zero silencioso.
 */
public record CadastrarCursoRequest(String codigo, String titulo, String descricao, Integer cargaHoraria) {
}
