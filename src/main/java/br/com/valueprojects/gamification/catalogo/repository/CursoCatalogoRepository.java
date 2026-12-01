package br.com.valueprojects.gamification.catalogo.repository;

import br.com.valueprojects.gamification.catalogo.entity.CursoCatalogoEntity;

import org.springframework.data.jpa.repository.JpaRepository;

public interface CursoCatalogoRepository extends JpaRepository<CursoCatalogoEntity, Long> {

    boolean existsByCodigo(String codigo);
}
