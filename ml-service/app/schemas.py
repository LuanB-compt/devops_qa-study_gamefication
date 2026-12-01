"""Contrato REST com o Core (Spring Boot). Campos em camelCase, como na API Java."""

from pydantic import BaseModel, Field

from app.domain import NivelCompetencia, PerfilColaborador, Predicao


class ClassificacaoRequest(BaseModel):
    colaboradorId: str = Field(min_length=1)
    cursosConcluidos: int = Field(ge=0)
    premium: bool = False

    def para_perfil(self) -> PerfilColaborador:
        return PerfilColaborador(
            colaborador_id=self.colaboradorId,
            cursos_concluidos=self.cursosConcluidos,
            premium=self.premium,
        )


class ClassificacaoResponse(BaseModel):
    colaboradorId: str
    nivel: NivelCompetencia
    score: float
    modeloVersao: str

    @classmethod
    def de(cls, perfil: PerfilColaborador, predicao: Predicao, modelo_versao: str) -> "ClassificacaoResponse":
        return cls(
            colaboradorId=perfil.colaborador_id,
            nivel=predicao.nivel,
            score=predicao.score,
            modeloVersao=modelo_versao,
        )


class HealthResponse(BaseModel):
    status: str
    modeloVersao: str
