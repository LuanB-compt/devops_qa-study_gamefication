"""Interface que todo modelo de classificação de competência deve implementar."""

from abc import ABC, abstractmethod

from app.domain import PerfilColaborador, Predicao


class ClassificadorDeCompetencia(ABC):
    """Contrato entre a API e o modelo.

    A API só conhece esta interface. Para usar um modelo real:

    1. Criar uma subclasse, por exemplo ``ClassificadorSklearn``, que carrega o
       artefato treinado (``joblib.load``) no ``__init__``. A instância é criada uma
       única vez, na subida do serviço.
    2. Em ``prever``, converter o ``PerfilColaborador`` no vetor de features do modelo
       e mapear a saída (``predict_proba``) para ``Predicao``.
    3. Registrar a classe na fábrica (``fabrica.py``) e escolhê-la com ``ML_CLASSIFICADOR``.

    Nada na API, no contrato REST ou no Core (Spring Boot) muda.
    """

    @property
    @abstractmethod
    def versao(self) -> str:
        """Identifica o modelo que respondeu (vai na resposta, para rastreabilidade)."""

    @abstractmethod
    def prever(self, perfil: PerfilColaborador) -> Predicao:
        """Classifica o nível de competência do colaborador."""
