"""Serviço de classificação de competência (RF02).

Monta a aplicação FastAPI e escolhe o classificador pela variável ``ML_CLASSIFICADOR``
(padrão: ``aleatorio``, o modelo simulado). Trocar por um modelo real é registrar uma
nova implementação de ``ClassificadorDeCompetencia``; o contrato REST não muda.
"""

import os

from fastapi import FastAPI

from app.api import router
from app.classificadores import CLASSIFICADOR_PADRAO, ClassificadorDeCompetencia, criar_classificador


def create_app(classificador: ClassificadorDeCompetencia | None = None) -> FastAPI:
    """Cria a aplicação. Os testes passam um classificador próprio; em execução, vem da fábrica."""
    app = FastAPI(title="competencia-ml", version="1.0.0")
    app.state.classificador = classificador or criar_classificador(
        os.getenv("ML_CLASSIFICADOR", CLASSIFICADOR_PADRAO)
    )
    app.include_router(router)
    return app


app = create_app()
