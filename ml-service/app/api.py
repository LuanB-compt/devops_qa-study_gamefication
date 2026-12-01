"""Rotas HTTP. Recebem o classificador por injeção de dependência e só traduzem o contrato."""

from typing import Annotated

from fastapi import APIRouter, Depends, Request

from app.classificadores import ClassificadorDeCompetencia
from app.schemas import ClassificacaoRequest, ClassificacaoResponse, HealthResponse

router = APIRouter()


def obter_classificador(request: Request) -> ClassificadorDeCompetencia:
    """Classificador criado uma única vez na subida do serviço (ver ``create_app``)."""
    return request.app.state.classificador


Classificador = Annotated[ClassificadorDeCompetencia, Depends(obter_classificador)]


@router.get("/health", response_model=HealthResponse)
def health(classificador: Classificador) -> HealthResponse:
    return HealthResponse(status="UP", modeloVersao=classificador.versao)


@router.post("/api/v1/classificacoes", response_model=ClassificacaoResponse)
def classificar(requisicao: ClassificacaoRequest, classificador: Classificador) -> ClassificacaoResponse:
    perfil = requisicao.para_perfil()
    predicao = classificador.prever(perfil)
    return ClassificacaoResponse.de(perfil, predicao, classificador.versao)
