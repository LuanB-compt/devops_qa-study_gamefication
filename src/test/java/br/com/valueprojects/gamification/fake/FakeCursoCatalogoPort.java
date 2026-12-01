package br.com.valueprojects.gamification.fake;

import br.com.valueprojects.gamification.catalogo.domain.CursoCatalogo;
import br.com.valueprojects.gamification.catalogo.service.CursoCatalogoPort;
import br.com.valueprojects.gamification.shared.RecursoDuplicadoException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Adapter em memória da {@link CursoCatalogoPort}: gera o id e reprova código repetido, como o banco. */
public class FakeCursoCatalogoPort implements CursoCatalogoPort {

    private final Map<Long, CursoCatalogo> persistidos = new LinkedHashMap<>();
    private long sequencia;

    @Override
    public CursoCatalogo salvar(CursoCatalogo curso) {
        if (existeCodigo(curso.getCodigo())) {
            throw new RecursoDuplicadoException("Código de curso já cadastrado: " + curso.getCodigo());
        }
        CursoCatalogo salvo = CursoCatalogo.restaurar(++sequencia, curso.getCodigo(), curso.getTitulo(),
                curso.getDescricao(), curso.getCargaHoraria());
        persistidos.put(salvo.getId(), salvo);
        return salvo;
    }

    @Override
    public Optional<CursoCatalogo> buscarPorId(Long id) {
        return Optional.ofNullable(persistidos.get(id));
    }

    @Override
    public boolean existeCodigo(String codigo) {
        return persistidos.values().stream().anyMatch(c -> c.getCodigo().equals(codigo));
    }

    @Override
    public List<CursoCatalogo> listar() {
        return new ArrayList<>(persistidos.values());
    }

    public int quantidade() {
        return persistidos.size();
    }
}
