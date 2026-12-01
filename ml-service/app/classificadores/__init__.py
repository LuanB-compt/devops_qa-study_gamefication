from app.classificadores.aleatorio import ClassificadorAleatorio
from app.classificadores.base import ClassificadorDeCompetencia
from app.classificadores.fabrica import CLASSIFICADOR_PADRAO, criar_classificador

__all__ = ["CLASSIFICADOR_PADRAO", "ClassificadorAleatorio", "ClassificadorDeCompetencia", "criar_classificador"]
