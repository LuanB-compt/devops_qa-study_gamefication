"""Tipos de domínio do classificador, independentes de FastAPI e de qualquer biblioteca de ML."""

from dataclasses import dataclass
from enum import Enum


class NivelCompetencia(str, Enum):
    """Classes que qualquer modelo pode prever. O valor é o trafegado no contrato REST."""

    INICIANTE = "INICIANTE"
    INTERMEDIARIO = "INTERMEDIARIO"
    AVANCADO = "AVANCADO"
    ESPECIALISTA = "ESPECIALISTA"


@dataclass(frozen=True)
class PerfilColaborador:
    """Features de entrada do modelo."""

    colaborador_id: str
    cursos_concluidos: int
    premium: bool


@dataclass(frozen=True)
class Predicao:
    """Saída do modelo: a classe prevista e a confiança, entre 0 e 1."""

    nivel: NivelCompetencia
    score: float

    def __post_init__(self) -> None:
        if not 0.0 <= self.score <= 1.0:
            raise ValueError(f"Score fora do intervalo [0, 1]: {self.score}")
