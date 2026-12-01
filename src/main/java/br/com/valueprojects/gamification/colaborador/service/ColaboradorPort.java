package br.com.valueprojects.gamification.colaborador.service;

import br.com.valueprojects.gamification.colaborador.domain.Colaborador;
import java.util.List;
import java.util.Optional;

/**
 * Porta de persistência do cadastro de colaboradores (RF01), em termos de domínio.
 * O caso de uso não sabe como/onde os colaboradores são guardados (ADR-002).
 */
public interface ColaboradorPort {

    /**
     * Grava um colaborador novo e o devolve com o id gerado.
     *
     * @throws br.com.valueprojects.gamification.shared.RecursoDuplicadoException se a matrícula já existir
     */
    Colaborador salvar(Colaborador colaborador);

    Optional<Colaborador> buscarPorId(Long id);

    boolean existeMatricula(String matricula);

    /** Todos os colaboradores, na ordem de cadastro. */
    List<Colaborador> listar();
}
