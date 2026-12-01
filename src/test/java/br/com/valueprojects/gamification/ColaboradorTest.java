package br.com.valueprojects.gamification;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.com.valueprojects.gamification.colaborador.domain.Colaborador;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

/** RF01: regras de cadastro do colaborador, no domínio puro (sem Spring e sem banco). */
public class ColaboradorTest {

    @Test
    public void deveCriarColaboradorNovoSemIdENormalizarOsCampos() {
        // Given / When
        Colaborador colaborador = Colaborador.novo("  M-001 ", " Ana Souza ", " Ana@Empresa.COM ", "  Analista ");

        // Then
        assertNull(colaborador.getId());
        assertEquals("M-001", colaborador.getMatricula());
        assertEquals("Ana Souza", colaborador.getNome());
        assertEquals("ana@empresa.com", colaborador.getEmail());
        assertEquals("Analista", colaborador.getCargo());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = "   ")
    public void cargoEmBrancoDeveVirarNulo(String cargo) {
        assertNull(Colaborador.novo("M-001", "Ana", "ana@empresa.com", cargo).getCargo());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = "   ")
    public void deveRejeitarMatriculaAusente(String matricula) {
        IllegalArgumentException erro = assertThrows(IllegalArgumentException.class,
                () -> Colaborador.novo(matricula, "Ana", "ana@empresa.com", null));
        assertTrue(erro.getMessage().contains("matricula"));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = "   ")
    public void deveRejeitarNomeAusente(String nome) {
        assertThrows(IllegalArgumentException.class, () -> Colaborador.novo("M-001", nome, "ana@empresa.com", null));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = { "   ", "ana", "ana@", "@empresa.com", "ana@empresa", "ana silva@empresa.com" })
    public void deveRejeitarEmailAusenteOuInvalido(String email) {
        assertThrows(IllegalArgumentException.class, () -> Colaborador.novo("M-001", "Ana", email, null));
    }

    @Test
    public void deveRejeitarCamposAcimaDoTamanhoMaximo() {
        String longo = "x".repeat(151);
        assertThrows(IllegalArgumentException.class,
                () -> Colaborador.novo("M".repeat(31), "Ana", "ana@empresa.com", null));
        assertThrows(IllegalArgumentException.class, () -> Colaborador.novo("M-001", longo, "ana@empresa.com", null));
        assertThrows(IllegalArgumentException.class,
                () -> Colaborador.novo("M-001", "Ana", "a".repeat(140) + "@empresa.com", null));
        assertThrows(IllegalArgumentException.class,
                () -> Colaborador.novo("M-001", "Ana", "ana@empresa.com", "c".repeat(101)));
    }

    @Test
    public void deveAceitarCamposNoTamanhoMaximo() {
        Colaborador colaborador = Colaborador.novo("M".repeat(30), "n".repeat(150), "ana@empresa.com",
                "c".repeat(100));
        assertEquals(30, colaborador.getMatricula().length());
    }

    @Test
    public void deveRestaurarComIdEExigirId() {
        Colaborador restaurado = Colaborador.restaurar(7L, "M-001", "Ana", "ana@empresa.com", null);
        assertEquals(7L, restaurado.getId());

        assertThrows(IllegalArgumentException.class,
                () -> Colaborador.restaurar(null, "M-001", "Ana", "ana@empresa.com", null));
    }

    @Test
    public void restaurarTambemValidaOsDados() {
        assertThrows(IllegalArgumentException.class, () -> Colaborador.restaurar(1L, "M-001", "Ana", "invalido", null));
    }

    @Test
    public void igualdadeDeveSerPelaMatricula() {
        Colaborador ana = Colaborador.novo("M-001", "Ana", "ana@empresa.com", null);
        Colaborador mesmaMatricula = Colaborador.restaurar(9L, "M-001", "Outro nome", "outro@empresa.com", "Gerente");
        Colaborador outro = Colaborador.novo("M-002", "Ana", "ana@empresa.com", null);

        assertEquals(ana, ana);
        assertEquals(ana, mesmaMatricula);
        assertEquals(ana.hashCode(), mesmaMatricula.hashCode());
        assertNotEquals(ana, outro);
        assertNotEquals(ana, null);
        assertNotEquals(ana, "M-001");
    }
}
