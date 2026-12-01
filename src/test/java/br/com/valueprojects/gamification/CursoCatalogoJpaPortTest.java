package br.com.valueprojects.gamification;

import br.com.valueprojects.gamification.catalogo.repository.CursoCatalogoJpaAdapter;
import br.com.valueprojects.gamification.catalogo.service.CursoCatalogoPort;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.context.annotation.Import;

/** Contrato da {@link CursoCatalogoPort} contra o adapter JPA REAL (H2). */
@DataJpaTest(properties = {
        "spring.jpa.database-platform=org.hibernate.dialect.H2Dialect",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
@Import(CursoCatalogoJpaAdapter.class)
public class CursoCatalogoJpaPortTest extends CursoCatalogoPortContract {

    @Autowired
    private CursoCatalogoJpaAdapter adapter;

    @Autowired
    private TestEntityManager em;

    @Override
    protected CursoCatalogoPort porta() {
        return adapter;
    }

    @Override
    protected void forcarLeituraDoBanco() {
        em.flush();
        em.clear();
    }
}
