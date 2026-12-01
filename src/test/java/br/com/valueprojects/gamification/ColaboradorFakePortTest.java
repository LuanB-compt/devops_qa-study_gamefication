package br.com.valueprojects.gamification;

import br.com.valueprojects.gamification.colaborador.service.ColaboradorPort;
import br.com.valueprojects.gamification.fake.FakeColaboradorPort;

/** Contrato da {@link ColaboradorPort} executado contra o adapter EM MEMÓRIA. */
public class ColaboradorFakePortTest extends ColaboradorPortContract {

    private final ColaboradorPort porta = new FakeColaboradorPort();

    @Override
    protected ColaboradorPort porta() {
        return porta;
    }
}
