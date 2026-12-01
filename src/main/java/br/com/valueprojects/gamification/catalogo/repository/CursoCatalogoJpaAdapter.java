package br.com.valueprojects.gamification.catalogo.repository;

import br.com.valueprojects.gamification.catalogo.domain.CursoCatalogo;
import br.com.valueprojects.gamification.catalogo.entity.CursoCatalogoEntity;
import br.com.valueprojects.gamification.catalogo.service.CursoCatalogoPort;
import br.com.valueprojects.gamification.shared.RecursoDuplicadoException;
import java.util.List;
import java.util.Optional;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;

/** Adapter JPA da {@link CursoCatalogoPort}: tradução domínio ↔ entity. */
@Component
public class CursoCatalogoJpaAdapter implements CursoCatalogoPort {

    private final CursoCatalogoRepository repository;

    public CursoCatalogoJpaAdapter(CursoCatalogoRepository repository) {
        this.repository = repository;
    }

    /** {@code saveAndFlush}: a constraint única falha aqui e vira 409, e não 500 no commit. */
    @Override
    public CursoCatalogo salvar(CursoCatalogo curso) {
        try {
            return repository.saveAndFlush(CursoCatalogoEntity.de(curso)).paraDominio();
        } catch (DataIntegrityViolationException e) {
            throw new RecursoDuplicadoException("Código de curso já cadastrado: " + curso.getCodigo(), e);
        }
    }

    @Override
    public Optional<CursoCatalogo> buscarPorId(Long id) {
        return repository.findById(id).map(CursoCatalogoEntity::paraDominio);
    }

    @Override
    public boolean existeCodigo(String codigo) {
        return repository.existsByCodigo(codigo);
    }

    @Override
    public List<CursoCatalogo> listar() {
        return repository.findAll(Sort.by("id")).stream().map(CursoCatalogoEntity::paraDominio).toList();
    }
}
