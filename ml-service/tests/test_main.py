import random

from fastapi.testclient import TestClient

from app.main import MODELO_VERSAO, NIVEIS, ClassificacaoRequest, app, classificar

client = TestClient(app)

PAYLOAD = {"colaboradorId": "Luan", "cursosConcluidos": 5, "premium": False}


def test_health_retorna_up():
    resposta = client.get("/health")

    assert resposta.status_code == 200
    assert resposta.json() == {"status": "UP"}


def test_classificacao_respeita_o_contrato():
    resposta = client.post("/api/v1/classificacoes", json=PAYLOAD)

    assert resposta.status_code == 200
    corpo = resposta.json()
    assert corpo["colaboradorId"] == "Luan"
    assert corpo["nivel"] in NIVEIS
    assert 0.5 <= corpo["score"] <= 1.0
    assert corpo["modeloVersao"] == MODELO_VERSAO


def test_classificacao_e_deterministica_com_semente_fixa():
    requisicao = ClassificacaoRequest(**PAYLOAD)

    primeira = classificar(requisicao, random.Random(42))
    segunda = classificar(requisicao, random.Random(42))

    assert primeira == segunda


def test_todos_os_niveis_podem_ser_sorteados():
    requisicao = ClassificacaoRequest(**PAYLOAD)
    rng = random.Random(0)

    sorteados = {classificar(requisicao, rng).nivel for _ in range(200)}

    assert sorteados == set(NIVEIS)


def test_payload_invalido_retorna_422():
    resposta = client.post("/api/v1/classificacoes", json={"colaboradorId": "", "cursosConcluidos": -1})

    assert resposta.status_code == 422
