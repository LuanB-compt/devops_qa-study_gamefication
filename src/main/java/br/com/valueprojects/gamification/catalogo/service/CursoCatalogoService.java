package br.com.valueprojects.gamification.catalogo.service;

import br.com.valueprojects.gamification.catalogo.domain.CursoCatalogo;
import br.com.valueprojects.gamification.catalogo.dto.CursoCatalogoResponse;
import br.com.valueprojects.gamification.shared.RecursoDuplicadoException;
import br.com.valueprojects.gamification.shared.RecursoNaoEncontradoException;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Application service do cadastro e da consulta do catálogo de cursos (RF01). Só orquestra:
 * o domínio valida, a porta persiste. Não conhece JPA (regra 4) nem os módulos de
 * gamificação ou de IA (regra 11 do ArquiteturaTest).
 */
@Service
public class CursoCatalogoService {

    private final CursoCatalogoPort cursoCatalogoPort;

    public CursoCatalogoService(CursoCatalogoPort cursoCatalogoPort) {
        this.cursoCatalogoPort = cursoCatalogoPort;
    }

    /**
     * @throws IllegalArgumentException   dados inválidos (regra do domínio)
     * @throws RecursoDuplicadoException  código já cadastrado
     */
    @Transactional
    public CursoCatalogoResponse cadastrar(String codigo, String titulo, String descricao, Integer cargaHoraria) {
        CursoCatalogo novo = CursoCatalogo.novo(codigo, titulo, descricao, cargaHoraria);
        if (cursoCatalogoPort.existeCodigo(novo.getCodigo())) {
            throw new RecursoDuplicadoException("Código de curso já cadastrado: " + novo.getCodigo());
        }
        return CursoCatalogoResponse.de(cursoCatalogoPort.salvar(novo));
    }

    @Transactional(readOnly = true)
    public List<CursoCatalogoResponse> listar() {
        return cursoCatalogoPort.listar().stream().map(CursoCatalogoResponse::de).toList();
    }

    /** @throws RecursoNaoEncontradoException se não existir */
    @Transactional(readOnly = true)
    public CursoCatalogoResponse buscarPorId(Long id) {
        return cursoCatalogoPort.buscarPorId(id)
                .map(CursoCatalogoResponse::de)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Curso não encontrado no catálogo: " + id));
    }
}
