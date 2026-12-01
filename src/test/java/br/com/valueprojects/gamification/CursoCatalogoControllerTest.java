package br.com.valueprojects.gamification;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.com.valueprojects.gamification.catalogo.controller.CursoCatalogoController;
import br.com.valueprojects.gamification.catalogo.dto.CursoCatalogoResponse;
import br.com.valueprojects.gamification.catalogo.service.CursoCatalogoService;
import br.com.valueprojects.gamification.shared.ApiExceptionHandler;
import br.com.valueprojects.gamification.shared.RecursoDuplicadoException;
import br.com.valueprojects.gamification.shared.RecursoNaoEncontradoException;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

/** RF01: contrato HTTP de {@code /api/catalogo/cursos} (201, 200, 400, 404 e 409), service mockado. */
public class CursoCatalogoControllerTest {

    private static final String CORPO = """
            {"codigo":"JAVA-01","titulo":"Java","descricao":"Intro","cargaHoraria":40}
            """;

    private CursoCatalogoService service;
    private MockMvc mvc;

    @BeforeEach
    void montar() {
        service = mock(CursoCatalogoService.class);
        mvc = MockMvcBuilders.standaloneSetup(new CursoCatalogoController(service))
                .setControllerAdvice(new ApiExceptionHandler()).build();
    }

    @Test
    public void deveResponder201ComLocationAoCadastrar() throws Exception {
        when(service.cadastrar("JAVA-01", "Java", "Intro", 40))
                .thenReturn(new CursoCatalogoResponse(3L, "JAVA-01", "Java", "Intro", 40));

        mvc.perform(post("/api/catalogo/cursos").contentType(MediaType.APPLICATION_JSON).content(CORPO))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/catalogo/cursos/3"))
                .andExpect(jsonPath("$.codigo").value("JAVA-01"))
                .andExpect(jsonPath("$.cargaHoraria").value(40));
    }

    @Test
    public void cargaHorariaAusenteDeveChegarComoNuloAoService() throws Exception {
        when(service.cadastrar("JAVA-01", "Java", null, null))
                .thenThrow(new IllegalArgumentException("cargaHoraria deve ser maior que zero"));

        mvc.perform(post("/api/catalogo/cursos").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"codigo\":\"JAVA-01\",\"titulo\":\"Java\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(content().string("cargaHoraria deve ser maior que zero"));
    }

    @Test
    public void deveResponder400ParaCargaHorariaNaoNumericaSemChamarOService() throws Exception {
        mvc.perform(post("/api/catalogo/cursos").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"codigo\":\"JAVA-01\",\"titulo\":\"Java\",\"cargaHoraria\":\"muitas\"}"))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(service);
    }

    @Test
    public void deveResponder409ParaCodigoRepetido() throws Exception {
        when(service.cadastrar(any(), any(), any(), any()))
                .thenThrow(new RecursoDuplicadoException("Código de curso já cadastrado: JAVA-01"));

        mvc.perform(post("/api/catalogo/cursos").contentType(MediaType.APPLICATION_JSON).content(CORPO))
                .andExpect(status().isConflict());
    }

    @Test
    public void deveResponder200ComALista() throws Exception {
        when(service.listar()).thenReturn(List.of(new CursoCatalogoResponse(1L, "JAVA-01", "Java", null, 40)));

        mvc.perform(get("/api/catalogo/cursos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].titulo").value("Java"));
    }

    @Test
    public void deveResponder200AoBuscarPorId() throws Exception {
        when(service.buscarPorId(1L)).thenReturn(new CursoCatalogoResponse(1L, "JAVA-01", "Java", null, 40));

        mvc.perform(get("/api/catalogo/cursos/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    public void deveResponder404ParaIdInexistente() throws Exception {
        when(service.buscarPorId(99L)).thenThrow(new RecursoNaoEncontradoException("Curso não encontrado no catálogo: 99"));

        mvc.perform(get("/api/catalogo/cursos/99"))
                .andExpect(status().isNotFound());
    }
}
