package br.com.valueprojects.gamification.competencia.controller;

import br.com.valueprojects.gamification.competencia.dto.ClassificacaoResponse;
import br.com.valueprojects.gamification.competencia.service.ClassificacaoDeCompetenciaService;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * RF02: classifica o nível de competência do aluno/colaborador pelo serviço de ML.
 * POST porque cada chamada é uma nova inferência (o resultado pode mudar).
 */
@RestController
@RequestMapping("/api/alunos/{alunoNome}/classificacao")
public class ClassificacaoController {

    private final ClassificacaoDeCompetenciaService service;

    public ClassificacaoController(ClassificacaoDeCompetenciaService service) {
        this.service = service;
    }

    @PostMapping
    public ClassificacaoResponse classificar(@PathVariable String alunoNome) {
        return service.classificar(alunoNome);
    }
}
