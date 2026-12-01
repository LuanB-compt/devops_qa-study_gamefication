"""Escolhe a implementação do classificador pelo nome (variável ``ML_CLASSIFICADOR``)."""

from collections.abc import Callable

from app.classificadores.aleatorio import ClassificadorAleatorio
from app.classificadores.base import ClassificadorDeCompetencia

CLASSIFICADOR_PADRAO = "aleatorio"

# Um modelo real entra aqui, por exemplo: "sklearn": ClassificadorSklearn
_REGISTRO: dict[str, Callable[[], ClassificadorDeCompetencia]] = {
    "aleatorio": ClassificadorAleatorio,
}


def criar_classificador(nome: str = CLASSIFICADOR_PADRAO) -> ClassificadorDeCompetencia:
    """Instancia o classificador registrado. Nome desconhecido impede a subida do serviço."""
    try:
        fabrica = _REGISTRO[nome]
    except KeyError:
        disponiveis = ", ".join(sorted(_REGISTRO))
        raise ValueError(f"Classificador desconhecido: {nome!r}. Disponíveis: {disponiveis}") from None
    return fabrica()
