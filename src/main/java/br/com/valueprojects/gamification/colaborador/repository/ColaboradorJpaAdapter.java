package br.com.valueprojects.gamification.colaborador.repository;

import br.com.valueprojects.gamification.colaborador.domain.Colaborador;
import br.com.valueprojects.gamification.colaborador.entity.ColaboradorEntity;
import br.com.valueprojects.gamification.colaborador.service.ColaboradorPort;
import br.com.valueprojects.gamification.shared.RecursoDuplicadoException;
import java.util.List;
import java.util.Optional;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;

/** Adapter JPA da {@link ColaboradorPort}: tradução domínio ↔ entity. */
@Component
public class ColaboradorJpaAdapter implements ColaboradorPort {

    private final ColaboradorRepository repository;

    public ColaboradorJpaAdapter(ColaboradorRepository repository) {
        this.repository = repository;
    }

    /**
     * {@code saveAndFlush} faz a constraint única falhar aqui, e não no commit: dois cadastros
     * simultâneos da mesma matrícula passam pela checagem do service, mas o segundo vira 409.
     */
    @Override
    public Colaborador salvar(Colaborador colaborador) {
        try {
            return repository.saveAndFlush(ColaboradorEntity.de(colaborador)).paraDominio();
        } catch (DataIntegrityViolationException e) {
            throw new RecursoDuplicadoException("Matrícula já cadastrada: " + colaborador.getMatricula(), e);
        }
    }

    @Override
    public Optional<Colaborador> buscarPorId(Long id) {
        return repository.findById(id).map(ColaboradorEntity::paraDominio);
    }

    @Override
    public boolean existeMatricula(String matricula) {
        return repository.existsByMatricula(matricula);
    }

    @Override
    public List<Colaborador> listar() {
        return repository.findAll(Sort.by("id")).stream().map(ColaboradorEntity::paraDominio).toList();
    }
}
