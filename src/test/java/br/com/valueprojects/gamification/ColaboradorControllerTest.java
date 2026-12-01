package br.com.valueprojects.gamification;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.com.valueprojects.gamification.colaborador.controller.ColaboradorController;
import br.com.valueprojects.gamification.colaborador.dto.ColaboradorResponse;
import br.com.valueprojects.gamification.colaborador.service.ColaboradorService;
import br.com.valueprojects.gamification.shared.ApiExceptionHandler;
import br.com.valueprojects.gamification.shared.RecursoDuplicadoException;
import br.com.valueprojects.gamification.shared.RecursoNaoEncontradoException;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

/**
 * RF01: contrato HTTP de {@code /api/colaboradores} (201, 200, 400, 404 e 409), com MockMvc
 * standalone + {@code ApiExceptionHandler} e o service mockado (Mockito): sem Spring e sem banco.
 */
public class ColaboradorControllerTest {

    private static final String CORPO = """
            {"matricula":"M-001","nome":"Ana","email":"ana@empresa.com","cargo":"Analista"}
            """;

    private ColaboradorService service;
    private MockMvc mvc;

    @BeforeEach
    void montar() {
        service = mock(ColaboradorService.class);
        mvc = MockMvcBuilders.standaloneSetup(new ColaboradorController(service))
                .setControllerAdvice(new ApiExceptionHandler()).build();
    }

    @Test
    public void deveResponder201ComLocationAoCadastrar() throws Exception {
        when(service.cadastrar("M-001", "Ana", "ana@empresa.com", "Analista"))
                .thenReturn(new ColaboradorResponse(1L, "M-001", "Ana", "ana@empresa.com", "Analista"));

        mvc.perform(post("/api/colaboradores").contentType(MediaType.APPLICATION_JSON).content(CORPO))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/colaboradores/1"))
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.matricula").value("M-001"))
                .andExpect(jsonPath("$.email").value("ana@empresa.com"));
    }

    @Test
    public void deveResponder400QuandoODominioRejeitarOsDados() throws Exception {
        when(service.cadastrar(any(), any(), any(), any())).thenThrow(new IllegalArgumentException("email inválido"));

        mvc.perform(post("/api/colaboradores").contentType(MediaType.APPLICATION_JSON).content(CORPO))
                .andExpect(status().isBadRequest())
                .andExpect(content().string("email inválido"));
    }

    @Test
    public void deveResponder400ParaJsonMalformadoSemChamarOService() throws Exception {
        mvc.perform(post("/api/colaboradores").contentType(MediaType.APPLICATION_JSON).content("{nao-e-json"))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(service);
    }

    @Test
    public void deveResponder409ParaMatriculaRepetida() throws Exception {
        when(service.cadastrar(any(), any(), any(), any()))
                .thenThrow(new RecursoDuplicadoException("Matrícula já cadastrada: M-001"));

        mvc.perform(post("/api/colaboradores").contentType(MediaType.APPLICATION_JSON).content(CORPO))
                .andExpect(status().isConflict())
                .andExpect(content().string("Matrícula já cadastrada: M-001"));
    }

    @Test
    public void deveResponder200ComALista() throws Exception {
        when(service.listar()).thenReturn(List.of(
                new ColaboradorResponse(1L, "M-001", "Ana", "ana@empresa.com", null),
                new ColaboradorResponse(2L, "M-002", "Bia", "bia@empresa.com", "Gerente")));

        mvc.perform(get("/api/colaboradores"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[1].matricula").value("M-002"));
    }

    @Test
    public void deveResponder200AoBuscarPorId() throws Exception {
        when(service.buscarPorId(1L)).thenReturn(new ColaboradorResponse(1L, "M-001", "Ana", "ana@empresa.com", null));

        mvc.perform(get("/api/colaboradores/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Ana"));
        verify(service).buscarPorId(1L);
    }

    @Test
    public void deveResponder404ParaIdInexistente() throws Exception {
        when(service.buscarPorId(99L)).thenThrow(new RecursoNaoEncontradoException("Colaborador não encontrado: 99"));

        mvc.perform(get("/api/colaboradores/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    public void deveResponder400ParaIdNaoNumerico() throws Exception {
        mvc.perform(get("/api/colaboradores/abc"))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(service);
    }
}
