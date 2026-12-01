package br.com.valueprojects.gamification.shared;

/**
 * Erro de negócio "recurso já cadastrado" (ex.: matrícula de colaborador ou código de
 * curso repetidos), neutro em relação à tecnologia. A API traduz para HTTP 409.
 *
 * <p>Os adapters JPA também traduzem a violação da constraint única para esta exceção,
 * para que um cadastro concorrente não vaze como erro 500 do banco.
 */
public class RecursoDuplicadoException extends RuntimeException {

    public RecursoDuplicadoException(String mensagem) {
        super(mensagem);
    }

    public RecursoDuplicadoException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}
