package br.com.valueprojects.gamification.colaborador.service;

import br.com.valueprojects.gamification.colaborador.domain.Colaborador;
import br.com.valueprojects.gamification.colaborador.dto.ColaboradorResponse;
import br.com.valueprojects.gamification.shared.RecursoDuplicadoException;
import br.com.valueprojects.gamification.shared.RecursoNaoEncontradoException;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Application service do cadastro e da consulta de colaboradores (RF01). Só orquestra:
 * o domínio valida os dados, a porta persiste. Não conhece JPA (regra 4 do ArquiteturaTest)
 * nem os módulos de gamificação ou de IA (regra 11).
 */
@Service
public class ColaboradorService {

    private final ColaboradorPort colaboradorPort;

    public ColaboradorService(ColaboradorPort colaboradorPort) {
        this.colaboradorPort = colaboradorPort;
    }

    /**
     * @throws IllegalArgumentException   dados inválidos (regra do domínio)
     * @throws RecursoDuplicadoException  matrícula já cadastrada
     */
    @Transactional
    public ColaboradorResponse cadastrar(String matricula, String nome, String email, String cargo) {
        Colaborador novo = Colaborador.novo(matricula, nome, email, cargo);
        if (colaboradorPort.existeMatricula(novo.getMatricula())) {
            throw new RecursoDuplicadoException("Matrícula já cadastrada: " + novo.getMatricula());
        }
        return ColaboradorResponse.de(colaboradorPort.salvar(novo));
    }

    @Transactional(readOnly = true)
    public List<ColaboradorResponse> listar() {
        return colaboradorPort.listar().stream().map(ColaboradorResponse::de).toList();
    }

    /** @throws RecursoNaoEncontradoException se não existir */
    @Transactional(readOnly = true)
    public ColaboradorResponse buscarPorId(Long id) {
        return colaboradorPort.buscarPorId(id)
                .map(ColaboradorResponse::de)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Colaborador não encontrado: " + id));
    }
}
