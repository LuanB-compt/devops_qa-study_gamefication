package br.com.valueprojects.gamification.colaborador.controller;

import br.com.valueprojects.gamification.colaborador.dto.CadastrarColaboradorRequest;
import br.com.valueprojects.gamification.colaborador.dto.ColaboradorResponse;
import br.com.valueprojects.gamification.colaborador.service.ColaboradorService;
import java.net.URI;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * RF01: cadastro e consulta de colaboradores.
 * 201 no cadastro, 400 para dados inválidos, 404 para id inexistente e 409 para matrícula
 * repetida (os dois últimos pelo {@code ApiExceptionHandler}).
 */
@RestController
@RequestMapping("/api/colaboradores")
public class ColaboradorController {

    private final ColaboradorService colaboradorService;

    public ColaboradorController(ColaboradorService colaboradorService) {
        this.colaboradorService = colaboradorService;
    }

    @PostMapping
    public ResponseEntity<ColaboradorResponse> cadastrar(@RequestBody CadastrarColaboradorRequest request) {
        ColaboradorResponse criado = colaboradorService.cadastrar(
                request.matricula(), request.nome(), request.email(), request.cargo());
        return ResponseEntity.created(URI.create("/api/colaboradores/" + criado.id())).body(criado);
    }

    @GetMapping
    public List<ColaboradorResponse> listar() {
        return colaboradorService.listar();
    }

    @GetMapping("/{id}")
    public ColaboradorResponse buscar(@PathVariable Long id) {
        return colaboradorService.buscarPorId(id);
    }

    /**
     * Validação do domínio vira 400 só neste controller: um handler global de
     * IllegalArgumentException mudaria o status de erro dos endpoints já existentes.
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<String> tratarDadosInvalidos(IllegalArgumentException ex) {
        return ResponseEntity.badRequest().body(ex.getMessage());
    }
}
