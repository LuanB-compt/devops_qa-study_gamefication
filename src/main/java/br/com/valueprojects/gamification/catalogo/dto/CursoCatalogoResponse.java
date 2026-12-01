package br.com.valueprojects.gamification.catalogo.dto;

import br.com.valueprojects.gamification.catalogo.domain.CursoCatalogo;

public record CursoCatalogoResponse(Long id, String codigo, String titulo, String descricao, int cargaHoraria) {

    public static CursoCatalogoResponse de(CursoCatalogo curso) {
        return new CursoCatalogoResponse(curso.getId(), curso.getCodigo(), curso.getTitulo(), curso.getDescricao(),
                curso.getCargaHoraria());
    }
}
