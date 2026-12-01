package br.com.valueprojects.gamification.catalogo.domain;

import java.util.Locale;
import java.util.Objects;
import java.util.regex.Pattern;

/**
 * RF01 (AF): curso do catálogo da plataforma de educação corporativa.
 *
 * <p>Não confundir com o VO {@code aluno.vo.Curso} nem com a tabela {@code curso} do módulo
 * {@code curso}, que registram só o nome do curso concluído na gamificação. O catálogo tem
 * módulo e tabela próprios ({@code curso_catalogo}) para não alterar o schema existente
 * (ADR-006).
 *
 * <p>Identidade de negócio: o {@code codigo} (único, normalizado em maiúsculas).
 */
public final class CursoCatalogo {

    public static final int TAMANHO_MAXIMO_CODIGO = 30;
    public static final int TAMANHO_MAXIMO_TITULO = 150;
    public static final int TAMANHO_MAXIMO_DESCRICAO = 1000;

    private static final Pattern CODIGO = Pattern.compile("^[A-Z0-9][A-Z0-9-]*$");

    private final Long id;
    private final String codigo;
    private final String titulo;
    private final String descricao;
    private final int cargaHoraria;

    private CursoCatalogo(Long id, String codigo, String titulo, String descricao, Integer cargaHoraria) {
        this.id = id;
        this.codigo = codigoValido(codigo);
        this.titulo = obrigatorio(titulo, "titulo", TAMANHO_MAXIMO_TITULO);
        this.descricao = opcional(descricao, "descricao", TAMANHO_MAXIMO_DESCRICAO);
        this.cargaHoraria = cargaHorariaValida(cargaHoraria);
    }

    /** Novo curso: ainda sem id. {@code cargaHoraria} em horas, maior que zero. */
    public static CursoCatalogo novo(String codigo, String titulo, String descricao, Integer cargaHoraria) {
        return new CursoCatalogo(null, codigo, titulo, descricao, cargaHoraria);
    }

    /** Reidratação a partir do estado persistido. */
    public static CursoCatalogo restaurar(Long id, String codigo, String titulo, String descricao,
            Integer cargaHoraria) {
        if (id == null) {
            throw new IllegalArgumentException("id é obrigatório para restaurar um curso");
        }
        return new CursoCatalogo(id, codigo, titulo, descricao, cargaHoraria);
    }

    public Long getId() {
        return id;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getTitulo() {
        return titulo;
    }

    /** Pode ser {@code null}: a descrição é opcional. */
    public String getDescricao() {
        return descricao;
    }

    public int getCargaHoraria() {
        return cargaHoraria;
    }

    private static String codigoValido(String codigo) {
        String normalizado = obrigatorio(codigo, "codigo", TAMANHO_MAXIMO_CODIGO).toUpperCase(Locale.ROOT);
        if (!CODIGO.matcher(normalizado).matches()) {
            throw new IllegalArgumentException("codigo deve conter apenas letras, números e hífen: " + codigo);
        }
        return normalizado;
    }

    private static int cargaHorariaValida(Integer cargaHoraria) {
        if (cargaHoraria == null || cargaHoraria <= 0) {
            throw new IllegalArgumentException("cargaHoraria deve ser maior que zero");
        }
        return cargaHoraria;
    }

    private static String obrigatorio(String valor, String campo, int tamanhoMaximo) {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException(campo + " é obrigatório");
        }
        return limitado(valor.strip(), campo, tamanhoMaximo);
    }

    private static String opcional(String valor, String campo, int tamanhoMaximo) {
        if (valor == null || valor.isBlank()) {
            return null;
        }
        return limitado(valor.strip(), campo, tamanhoMaximo);
    }

    private static String limitado(String valor, String campo, int tamanhoMaximo) {
        if (valor.length() > tamanhoMaximo) {
            throw new IllegalArgumentException(campo + " deve ter no máximo " + tamanhoMaximo + " caracteres");
        }
        return valor;
    }

    /** Igualdade pela identidade de negócio (código). */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        return codigo.equals(((CursoCatalogo) obj).codigo);
    }

    @Override
    public int hashCode() {
        return Objects.hash(codigo);
    }
}
