package br.com.valueprojects.gamification.colaborador.domain;

import java.util.Locale;
import java.util.Objects;
import java.util.regex.Pattern;

/**
 * RF01 (AF): colaborador da empresa cliente da plataforma de educação corporativa.
 *
 * <p>Entidade independente do {@code Aluno} da gamificação (decisão do ADR-006): o
 * cadastro não conhece os módulos de IA nem as regras de gamificação. As validações
 * de cadastro moram aqui, no domínio, e não em anotações de framework (ADR-002):
 * o objeto nunca existe em estado inválido.
 *
 * <p>Identidade de negócio: a {@code matricula} (única). O {@code id} é técnico e só
 * existe depois de persistido.
 */
public final class Colaborador {

    public static final int TAMANHO_MAXIMO_MATRICULA = 30;
    public static final int TAMANHO_MAXIMO_NOME = 150;
    public static final int TAMANHO_MAXIMO_EMAIL = 150;
    public static final int TAMANHO_MAXIMO_CARGO = 100;

    private static final Pattern EMAIL = Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");

    private final Long id;
    private final String matricula;
    private final String nome;
    private final String email;
    private final String cargo;

    private Colaborador(Long id, String matricula, String nome, String email, String cargo) {
        this.id = id;
        this.matricula = obrigatorio(matricula, "matricula", TAMANHO_MAXIMO_MATRICULA);
        this.nome = obrigatorio(nome, "nome", TAMANHO_MAXIMO_NOME);
        this.email = emailValido(email);
        this.cargo = opcional(cargo, "cargo", TAMANHO_MAXIMO_CARGO);
    }

    /** Novo cadastro: ainda sem id. Normaliza espaços e o e-mail (minúsculas). */
    public static Colaborador novo(String matricula, String nome, String email, String cargo) {
        return new Colaborador(null, matricula, nome, email, cargo);
    }

    /** Reidratação a partir do estado persistido. */
    public static Colaborador restaurar(Long id, String matricula, String nome, String email, String cargo) {
        if (id == null) {
            throw new IllegalArgumentException("id é obrigatório para restaurar um colaborador");
        }
        return new Colaborador(id, matricula, nome, email, cargo);
    }

    public Long getId() {
        return id;
    }

    public String getMatricula() {
        return matricula;
    }

    public String getNome() {
        return nome;
    }

    public String getEmail() {
        return email;
    }

    /** Pode ser {@code null}: o cargo é opcional. */
    public String getCargo() {
        return cargo;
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

    private static String emailValido(String email) {
        String normalizado = obrigatorio(email, "email", TAMANHO_MAXIMO_EMAIL).toLowerCase(Locale.ROOT);
        if (!EMAIL.matcher(normalizado).matches()) {
            throw new IllegalArgumentException("email inválido: " + email);
        }
        return normalizado;
    }

    /** Igualdade pela identidade de negócio (matrícula). */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        return matricula.equals(((Colaborador) obj).matricula);
    }

    @Override
    public int hashCode() {
        return Objects.hash(matricula);
    }
}
