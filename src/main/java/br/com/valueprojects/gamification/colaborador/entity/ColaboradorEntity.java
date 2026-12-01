package br.com.valueprojects.gamification.colaborador.entity;

import br.com.valueprojects.gamification.colaborador.domain.Colaborador;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Representação persistida (JPA) de um {@link Colaborador}. Em PROD ({@code ddl-auto=validate})
 * a tabela é criada por {@code scripts/sql/colaborador_catalogo.sql}.
 */
@Entity
@Table(name = "colaborador")
public class ColaboradorEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = Colaborador.TAMANHO_MAXIMO_MATRICULA)
    private String matricula;

    @Column(nullable = false, length = Colaborador.TAMANHO_MAXIMO_NOME)
    private String nome;

    @Column(nullable = false, length = Colaborador.TAMANHO_MAXIMO_EMAIL)
    private String email;

    @Column(length = Colaborador.TAMANHO_MAXIMO_CARGO)
    private String cargo;

    protected ColaboradorEntity() {
        // exigido pelo JPA
    }

    /** Tradução domínio -> entity (cadastro novo: o id é gerado pelo banco). */
    public static ColaboradorEntity de(Colaborador colaborador) {
        ColaboradorEntity entity = new ColaboradorEntity();
        entity.matricula = colaborador.getMatricula();
        entity.nome = colaborador.getNome();
        entity.email = colaborador.getEmail();
        entity.cargo = colaborador.getCargo();
        return entity;
    }

    /** Tradução entity -> domínio. */
    public Colaborador paraDominio() {
        return Colaborador.restaurar(id, matricula, nome, email, cargo);
    }
}
