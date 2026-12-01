package br.com.valueprojects.gamification.catalogo.controller;

import br.com.valueprojects.gamification.catalogo.dto.CadastrarCursoRequest;
import br.com.valueprojects.gamification.catalogo.dto.CursoCatalogoResponse;
import br.com.valueprojects.gamification.catalogo.service.CursoCatalogoService;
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
 * RF01: cadastro e consulta do catálogo de cursos.
 * 201 no cadastro, 400 para dados inválidos, 404 para id inexistente e 409 para código
 * repetido (os dois últimos pelo {@code ApiExceptionHandler}).
 */
@RestController
@RequestMapping("/api/catalogo/cursos")
public class CursoCatalogoController {

    private final CursoCatalogoService cursoCatalogoService;

    public CursoCatalogoController(CursoCatalogoService cursoCatalogoService) {
        this.cursoCatalogoService = cursoCatalogoService;
    }

    @PostMapping
    public ResponseEntity<CursoCatalogoResponse> cadastrar(@RequestBody CadastrarCursoRequest request) {
        CursoCatalogoResponse criado = cursoCatalogoService.cadastrar(
                request.codigo(), request.titulo(), request.descricao(), request.cargaHoraria());
        return ResponseEntity.created(URI.create("/api/catalogo/cursos/" + criado.id())).body(criado);
    }

    @GetMapping
    public List<CursoCatalogoResponse> listar() {
        return cursoCatalogoService.listar();
    }

    @GetMapping("/{id}")
    public CursoCatalogoResponse buscar(@PathVariable Long id) {
        return cursoCatalogoService.buscarPorId(id);
    }

    /** Validação do domínio vira 400 só neste controller (ver {@code ColaboradorController}). */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<String> tratarDadosInvalidos(IllegalArgumentException ex) {
        return ResponseEntity.badRequest().body(ex.getMessage());
    }
}
