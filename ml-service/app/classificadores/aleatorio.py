"""Classificador simulado: substitui o modelo enquanto nenhum for treinado."""

import random

from app.classificadores.base import ClassificadorDeCompetencia
from app.domain import NivelCompetencia, PerfilColaborador, Predicao


class ClassificadorAleatorio(ClassificadorDeCompetencia):
    """Sorteia o nível (``random.choice``) e uma confiança entre 0,5 e 1.

    Ignora as features de propósito: serve só para validar a integração e o contrato.
    O gerador é injetável para que os testes sejam determinísticos.
    """

    VERSAO = "mock-random-1.0"
    _NIVEIS = tuple(NivelCompetencia)

    def __init__(self, rng: random.Random | None = None) -> None:
        self._rng = rng or random.Random()

    @property
    def versao(self) -> str:
        return self.VERSAO

    def prever(self, perfil: PerfilColaborador) -> Predicao:
        return Predicao(
            nivel=self._rng.choice(self._NIVEIS),
            score=round(self._rng.uniform(0.5, 1.0), 2),
        )
