"""Contrato HTTP, com o classificador trocado por um fixo (injeção pelo create_app)."""

import pytest
from fastapi.testclient import TestClient

from app.classificadores import ClassificadorDeCompetencia
from app.domain import NivelCompetencia, PerfilColaborador, Predicao
from app.main import create_app

PAYLOAD = {"colaboradorId": "Luan", "cursosConcluidos": 5, "premium": True}


class ClassificadorFixo(ClassificadorDeCompetencia):
    """Dublê de teste: responde sempre o mesmo e guarda o perfil recebido."""

    def __init__(self) -> None:
        self.ultimo_perfil: PerfilColaborador | None = None

    @property
    def versao(self) -> str:
        return "fixo-1.0"

    def prever(self, perfil: PerfilColaborador) -> Predicao:
        self.ultimo_perfil = perfil
        return Predicao(nivel=NivelCompetencia.AVANCADO, score=0.81)


@pytest.fixture
def classificador() -> ClassificadorFixo:
    return ClassificadorFixo()


@pytest.fixture
def client(classificador: ClassificadorFixo) -> TestClient:
    return TestClient(create_app(classificador))


def test_health_retorna_up_e_a_versao_do_modelo(client):
    resposta = client.get("/health")

    assert resposta.status_code == 200
    assert resposta.json() == {"status": "UP", "modeloVersao": "fixo-1.0"}


def test_classificacao_devolve_a_predicao_do_modelo_no_contrato(client):
    resposta = client.post("/api/v1/classificacoes", json=PAYLOAD)

    assert resposta.status_code == 200
    assert resposta.json() == {
        "colaboradorId": "Luan",
        "nivel": "AVANCADO",
        "score": 0.81,
        "modeloVersao": "fixo-1.0",
    }


def test_contrato_camel_case_vira_features_do_modelo(client, classificador):
    client.post("/api/v1/classificacoes", json=PAYLOAD)

    assert classificador.ultimo_perfil == PerfilColaborador(
        colaborador_id="Luan", cursos_concluidos=5, premium=True
    )


def test_payload_invalido_retorna_422_sem_chamar_o_modelo(client, classificador):
    resposta = client.post("/api/v1/classificacoes", json={"colaboradorId": "", "cursosConcluidos": -1})

    assert resposta.status_code == 422
    assert classificador.ultimo_perfil is None


def test_app_padrao_usa_o_classificador_aleatorio(monkeypatch):
    monkeypatch.delenv("ML_CLASSIFICADOR", raising=False)
    client = TestClient(create_app())

    corpo = client.post("/api/v1/classificacoes", json=PAYLOAD).json()

    assert corpo["nivel"] in {n.value for n in NivelCompetencia}
    assert corpo["modeloVersao"] == "mock-random-1.0"


def test_variavel_de_ambiente_com_classificador_desconhecido_impede_a_subida(monkeypatch):
    monkeypatch.setenv("ML_CLASSIFICADOR", "modelo-inexistente")

    with pytest.raises(ValueError):
        create_app()
