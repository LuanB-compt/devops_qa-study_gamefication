package br.com.valueprojects.gamification.fake;

import br.com.valueprojects.gamification.colaborador.domain.Colaborador;
import br.com.valueprojects.gamification.colaborador.service.ColaboradorPort;
import br.com.valueprojects.gamification.shared.RecursoDuplicadoException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Adapter em memória da {@link ColaboradorPort}. Simula o que o banco faz: gera o id e
 * reprova matrícula repetida (constraint única), para não esconder divergência do adapter JPA
 * (a mesma suíte de contrato roda nos dois).
 */
public class FakeColaboradorPort implements ColaboradorPort {

    private final Map<Long, Colaborador> persistidos = new LinkedHashMap<>();
    private long sequencia;

    @Override
    public Colaborador salvar(Colaborador colaborador) {
        if (existeMatricula(colaborador.getMatricula())) {
            throw new RecursoDuplicadoException("Matrícula já cadastrada: " + colaborador.getMatricula());
        }
        Colaborador salvo = Colaborador.restaurar(++sequencia, colaborador.getMatricula(), colaborador.getNome(),
                colaborador.getEmail(), colaborador.getCargo());
        persistidos.put(salvo.getId(), salvo);
        return salvo;
    }

    @Override
    public Optional<Colaborador> buscarPorId(Long id) {
        return Optional.ofNullable(persistidos.get(id));
    }

    @Override
    public boolean existeMatricula(String matricula) {
        return persistidos.values().stream().anyMatch(c -> c.getMatricula().equals(matricula));
    }

    @Override
    public List<Colaborador> listar() {
        return new ArrayList<>(persistidos.values());
    }

    public int quantidade() {
        return persistidos.size();
    }
}
