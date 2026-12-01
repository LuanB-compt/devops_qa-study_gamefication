"""Classificadores e fábrica, sem FastAPI."""

import random

import pytest

from app.classificadores import (
    CLASSIFICADOR_PADRAO,
    ClassificadorAleatorio,
    ClassificadorDeCompetencia,
    criar_classificador,
)
from app.domain import NivelCompetencia, PerfilColaborador, Predicao

PERFIL = PerfilColaborador(colaborador_id="Luan", cursos_concluidos=5, premium=False)


def test_aleatorio_implementa_a_interface():
    assert isinstance(ClassificadorAleatorio(), ClassificadorDeCompetencia)
    assert ClassificadorAleatorio().versao == "mock-random-1.0"


def test_aleatorio_e_deterministico_com_semente_fixa():
    primeira = ClassificadorAleatorio(random.Random(42)).prever(PERFIL)
    segunda = ClassificadorAleatorio(random.Random(42)).prever(PERFIL)

    assert primeira == segunda


def test_aleatorio_pode_sortear_todos_os_niveis_com_score_valido():
    classificador = ClassificadorAleatorio(random.Random(0))

    predicoes = [classificador.prever(PERFIL) for _ in range(200)]

    assert {p.nivel for p in predicoes} == set(NivelCompetencia)
    assert all(0.5 <= p.score <= 1.0 for p in predicoes)


def test_interface_nao_pode_ser_instanciada_sem_implementar_prever():
    with pytest.raises(TypeError):
        ClassificadorDeCompetencia()


def test_predicao_rejeita_score_fora_do_intervalo():
    with pytest.raises(ValueError):
        Predicao(nivel=NivelCompetencia.INICIANTE, score=1.5)


def test_fabrica_cria_o_classificador_padrao():
    assert CLASSIFICADOR_PADRAO == "aleatorio"
    assert isinstance(criar_classificador(), ClassificadorAleatorio)


def test_fabrica_rejeita_classificador_desconhecido():
    with pytest.raises(ValueError, match="Classificador desconhecido"):
        criar_classificador("modelo-inexistente")
