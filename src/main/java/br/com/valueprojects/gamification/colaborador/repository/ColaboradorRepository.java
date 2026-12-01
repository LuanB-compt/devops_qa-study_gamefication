package br.com.valueprojects.gamification.colaborador.repository;

import br.com.valueprojects.gamification.colaborador.entity.ColaboradorEntity;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ColaboradorRepository extends JpaRepository<ColaboradorEntity, Long> {

    boolean existsByMatricula(String matricula);
}
