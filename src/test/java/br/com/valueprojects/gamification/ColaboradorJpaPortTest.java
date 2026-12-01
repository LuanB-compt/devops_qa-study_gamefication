package br.com.valueprojects.gamification;

import br.com.valueprojects.gamification.colaborador.repository.ColaboradorJpaAdapter;
import br.com.valueprojects.gamification.colaborador.service.ColaboradorPort;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.context.annotation.Import;

/**
 * Contrato da {@link ColaboradorPort} contra o adapter JPA REAL (H2). Prova o ciclo
 * gravar/ler e que a constraint única do banco vira {@code RecursoDuplicadoException}.
 */
@DataJpaTest(properties = {
        "spring.jpa.database-platform=org.hibernate.dialect.H2Dialect",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
@Import(ColaboradorJpaAdapter.class)
public class ColaboradorJpaPortTest extends ColaboradorPortContract {

    @Autowired
    private ColaboradorJpaAdapter adapter;

    @Autowired
    private TestEntityManager em;

    @Override
    protected ColaboradorPort porta() {
        return adapter;
    }

    @Override
    protected void forcarLeituraDoBanco() {
        em.flush();
        em.clear();
    }
}
