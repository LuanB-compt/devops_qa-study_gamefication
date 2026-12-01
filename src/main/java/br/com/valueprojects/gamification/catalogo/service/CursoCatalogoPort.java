package br.com.valueprojects.gamification.catalogo.service;

import br.com.valueprojects.gamification.catalogo.domain.CursoCatalogo;
import java.util.List;
import java.util.Optional;

/** Porta de persistência do catálogo de cursos (RF01), em termos de domínio (ADR-002). */
public interface CursoCatalogoPort {

    /**
     * Grava um curso novo e o devolve com o id gerado.
     *
     * @throws br.com.valueprojects.gamification.shared.RecursoDuplicadoException se o código já existir
     */
    CursoCatalogo salvar(CursoCatalogo curso);

    Optional<CursoCatalogo> buscarPorId(Long id);

    boolean existeCodigo(String codigo);

    /** Todos os cursos, na ordem de cadastro. */
    List<CursoCatalogo> listar();
}
