package br.com.valueprojects.gamification.catalogo.entity;

import br.com.valueprojects.gamification.catalogo.domain.CursoCatalogo;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Representação persistida (JPA) de um {@link CursoCatalogo}. Tabela própria, separada da
 * tabela {@code curso} da gamificação. Em PROD ({@code ddl-auto=validate}) é criada por
 * {@code scripts/sql/colaborador_catalogo.sql}.
 */
@Entity
@Table(name = "curso_catalogo")
public class CursoCatalogoEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = CursoCatalogo.TAMANHO_MAXIMO_CODIGO)
    private String codigo;

    @Column(nullable = false, length = CursoCatalogo.TAMANHO_MAXIMO_TITULO)
    private String titulo;

    @Column(length = CursoCatalogo.TAMANHO_MAXIMO_DESCRICAO)
    private String descricao;

    @Column(name = "carga_horaria", nullable = false)
    private int cargaHoraria;

    protected CursoCatalogoEntity() {
        // exigido pelo JPA
    }

    /** Tradução domínio -> entity (cadastro novo: o id é gerado pelo banco). */
    public static CursoCatalogoEntity de(CursoCatalogo curso) {
        CursoCatalogoEntity entity = new CursoCatalogoEntity();
        entity.codigo = curso.getCodigo();
        entity.titulo = curso.getTitulo();
        entity.descricao = curso.getDescricao();
        entity.cargaHoraria = curso.getCargaHoraria();
        return entity;
    }

    /** Tradução entity -> domínio. */
    public CursoCatalogo paraDominio() {
        return CursoCatalogo.restaurar(id, codigo, titulo, descricao, cargaHoraria);
    }
}
