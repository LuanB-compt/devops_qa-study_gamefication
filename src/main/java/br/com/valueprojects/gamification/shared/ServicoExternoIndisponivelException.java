package br.com.valueprojects.gamification.shared;

/**
 * Um serviço externo (ex.: classificador de ML do RF02) não respondeu ou respondeu
 * fora do contrato. Neutra em relação à tecnologia: os casos de uso não conhecem o
 * cliente HTTP. A API traduz para HTTP 503.
 */
public class ServicoExternoIndisponivelException extends RuntimeException {

    public ServicoExternoIndisponivelException(String mensagem) {
        super(mensagem);
    }

    public ServicoExternoIndisponivelException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}
