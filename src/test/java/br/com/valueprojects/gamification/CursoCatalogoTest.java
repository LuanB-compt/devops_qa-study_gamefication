package br.com.valueprojects.gamification;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import br.com.valueprojects.gamification.catalogo.domain.CursoCatalogo;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

/** RF01: regras de cadastro do curso do catálogo, no domínio puro (sem Spring e sem banco). */
public class CursoCatalogoTest {

    @Test
    public void deveCriarCursoNovoSemIdENormalizarOsCampos() {
        // Given / When
        CursoCatalogo curso = CursoCatalogo.novo(" java-01 ", " Java Básico ", "  Introdução  ", 40);

        // Then
        assertNull(curso.getId());
        assertEquals("JAVA-01", curso.getCodigo());
        assertEquals("Java Básico", curso.getTitulo());
        assertEquals("Introdução", curso.getDescricao());
        assertEquals(40, curso.getCargaHoraria());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = "  ")
    public void descricaoEmBrancoDeveVirarNula(String descricao) {
        assertNull(CursoCatalogo.novo("JAVA-01", "Java", descricao, 1).getDescricao());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = { "  ", "JAVA 01", "-JAVA", "JAVA_01", "ÇÃO" })
    public void deveRejeitarCodigoAusenteOuComCaracteresInvalidos(String codigo) {
        assertThrows(IllegalArgumentException.class, () -> CursoCatalogo.novo(codigo, "Java", null, 10));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = "  ")
    public void deveRejeitarTituloAusente(String titulo) {
        assertThrows(IllegalArgumentException.class, () -> CursoCatalogo.novo("JAVA-01", titulo, null, 10));
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(ints = { 0, -1 })
    public void deveRejeitarCargaHorariaAusenteOuNaoPositiva(Integer cargaHoraria) {
        assertThrows(IllegalArgumentException.class, () -> CursoCatalogo.novo("JAVA-01", "Java", null, cargaHoraria));
    }

    @Test
    public void deveRejeitarCamposAcimaDoTamanhoMaximo() {
        assertThrows(IllegalArgumentException.class, () -> CursoCatalogo.novo("A".repeat(31), "Java", null, 1));
        assertThrows(IllegalArgumentException.class, () -> CursoCatalogo.novo("JAVA", "t".repeat(151), null, 1));
        assertThrows(IllegalArgumentException.class, () -> CursoCatalogo.novo("JAVA", "Java", "d".repeat(1001), 1));
    }

    @Test
    public void deveRestaurarComIdEExigirId() {
        assertEquals(3L, CursoCatalogo.restaurar(3L, "JAVA", "Java", null, 1).getId());
        assertThrows(IllegalArgumentException.class, () -> CursoCatalogo.restaurar(null, "JAVA", "Java", null, 1));
    }

    @Test
    public void igualdadeDeveSerPeloCodigoNormalizado() {
        CursoCatalogo java = CursoCatalogo.novo("java-01", "Java", null, 10);
        CursoCatalogo mesmoCodigo = CursoCatalogo.restaurar(5L, "JAVA-01", "Outro título", "x", 99);
        CursoCatalogo outro = CursoCatalogo.novo("PY-01", "Java", null, 10);

        assertEquals(java, java);
        assertEquals(java, mesmoCodigo);
        assertEquals(java.hashCode(), mesmoCodigo.hashCode());
        assertNotEquals(java, outro);
        assertNotEquals(java, null);
        assertNotEquals(java, "JAVA-01");
    }
}
