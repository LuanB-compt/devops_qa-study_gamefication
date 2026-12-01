"""Serviço de classificação de competência (RF02).

O "modelo" é SIMULADO: nenhuma feature é usada no cálculo. O nível sai de
``random.choice`` sobre um conjunto fixo e o score é uma confiança aleatória.
Trocar por um modelo real é mudar só ``classificar``; o contrato REST fica igual.
"""

import random

from fastapi import FastAPI
from pydantic import BaseModel, Field

NIVEIS = ("INICIANTE", "INTERMEDIARIO", "AVANCADO", "ESPECIALISTA")
MODELO_VERSAO = "mock-random-1.0"

app = FastAPI(title="competencia-ml", version="1.0.0")

_rng = random.Random()


class ClassificacaoRequest(BaseModel):
    colaboradorId: str = Field(min_length=1)
    cursosConcluidos: int = Field(ge=0)
    premium: bool = False


class ClassificacaoResponse(BaseModel):
    colaboradorId: str
    nivel: str
    score: float
    modeloVersao: str


def classificar(requisicao: ClassificacaoRequest, rng: random.Random = _rng) -> ClassificacaoResponse:
    """Simula a inferência. ``rng`` é injetável para os testes serem determinísticos."""
    return ClassificacaoResponse(
        colaboradorId=requisicao.colaboradorId,
        nivel=rng.choice(NIVEIS),
        score=round(rng.uniform(0.5, 1.0), 2),
        modeloVersao=MODELO_VERSAO,
    )


@app.get("/health")
def health() -> dict:
    return {"status": "UP"}


@app.post("/api/v1/classificacoes", response_model=ClassificacaoResponse)
def criar_classificacao(requisicao: ClassificacaoRequest) -> ClassificacaoResponse:
    return classificar(requisicao)
