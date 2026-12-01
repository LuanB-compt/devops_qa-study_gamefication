package br.com.valueprojects.gamification;

import br.com.valueprojects.gamification.catalogo.service.CursoCatalogoPort;
import br.com.valueprojects.gamification.fake.FakeCursoCatalogoPort;

/** Contrato da {@link CursoCatalogoPort} executado contra o adapter EM MEMÓRIA. */
public class CursoCatalogoFakePortTest extends CursoCatalogoPortContract {

    private final CursoCatalogoPort porta = new FakeCursoCatalogoPort();

    @Override
    protected CursoCatalogoPort porta() {
        return porta;
    }
}
