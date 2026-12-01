# ADR-005: Serviço Python Dedicado, Integrado por REST Síncrono, para Classificar o Nível de Competência

| Campo | Valor |
|---|---|
| **Status** | Aceito |
| **Data** | 2026-11-30 |
| **Decisor** | Tech Lead (equipe: Luan Bruno Domingues de Oliveira, Juan Pedro Jerônimo Guilen) |
| **Escopo** | Estudo de caso da AF ([contexto](../contexto/AF_Facens_v3.md)) — RF02: classificação de competência com ML |
| **Relacionado a** | [ADR-001](ADR_desafio1.md) (Monólito Modular), [ADR-002](ADR_desafio2.md) (Ports & Adapters) |
| **Rastreabilidade** | RF → RNF → ASR + RPC → Alternativas → ADR → C4 → Evidência |

## 1. Contexto

O RF02 pede que o nível de competência do colaborador seja classificado por um modelo de ML, e o case define Python para ML e REST para a comunicação entre aplicações. O Core continua em Spring Boot e já usa portas e adapters (ADR-002), mas até aqui não tinha nenhum cliente HTTP para serviço externo.

Nesta etapa, o modelo é **simulado**: o serviço devolve uma classe sorteada (`random.choice`) entre `INICIANTE`, `INTERMEDIARIO`, `AVANCADO` e `ESPECIALISTA`, com um score aleatório. O que importa decidir agora é **onde o ML mora e como o Core fala com ele**, para que o modelo real substitua o simulado sem mexer no Core.

No projeto, o "colaborador" do case é o **aluno** já existente. Suas features (`cursosConcluidos` e plano Premium) são enviadas ao classificador.

## 2. Requisitos e Restrições

- **RF (Requisito Funcional):**
  - **RF02 — Classificação de competência:** classificar o nível de competência do colaborador utilizando ML e devolver o resultado pela API do Core.
- **RNFs (FURPS+) diretamente ligados ao RF02:**
  - **Modificabilidade** (Supportability): trocar o modelo simulado por um real sem alterar o Core.
  - **Testabilidade** (Supportability): testar a integração na pipeline sem depender do container Python.
- **RPCs (Restrições e Premissas):**
  - Python para ML e REST entre aplicações (premissa do case).
  - Core em Java 17 / Spring Boot, monólito modular (ADR-001), com services dependendo de portas (ADR-002).
  - Simplificação desta etapa: FastAPI leve, **sem treinar nem carregar modelo**.
  - Pipeline Jenkins existente, cujo agente tem Maven e Docker, mas não Python.

## 3. ASRs (Architecturally Significant Requirements)

Foi priorizado **um** ASR:

| ASR | Por que é arquiteturalmente significativo | O que altera | Cenário de qualidade |
|---|---|---|---|
| **ASR-7 — Modificabilidade do classificador** | O modelo é o componente com maior chance de mudar (do simulado para um modelo treinado, com outra stack e outro ciclo de vida). | **Implantação e dependências:** o ML vira um container próprio, e o Core só o conhece por uma porta e um contrato JSON. | Trocar `random.choice` por um modelo real altera só o `ml-service`, sem mudar classe do Core. Se o caso de uso passar a depender de HTTP, o ArchUnit reprova o build. |

A **testabilidade** é uma qualidade de apoio: o adapter é testado com HTTP simulado e o caso de uso com um fake. Por isso a pipeline não precisa do container Python.

## 4. Alternativas e Trade-offs

| Alternativa | Pontos positivos | Pontos negativos | Veredito |
|---|---|---|---|
| **A. Classificar dentro do Core (Java)** | Sem rede, sem container novo. | Contraria a premissa de Python para ML; o ecossistema de ML em Java é mais pobre; o modelo real acoplaria o ciclo de deploy do Core. | Descartada |
| **B. Serviço Python + REST síncrono** | Resposta imediata ao usuário; contrato simples (JSON); stack própria para ML; um container a mais, leve. | Acoplamento temporal: com o serviço fora do ar, a classificação falha (HTTP 503); latência de rede. | **Escolhida** |
| **C. Serviço Python + RabbitMQ** | Desacoplamento temporal; tolera indisponibilidade. | A classificação é consulta com resposta imediata, então exigiria polling ou callback. Acrescenta um broker para um fluxo request/response. | Descartada para o RF02 |

## 5. Decisão do Tech Lead

**Adotamos um serviço Python dedicado (`ml-service`, FastAPI), integrado ao Core por REST síncrono, atrás de uma porta no módulo novo `competencia` (alternativa B).**

**Contrato REST (Core → `ml-service`):**

```http
POST /api/v1/classificacoes
{ "colaboradorId": "Ana", "cursosConcluidos": 5, "premium": false }

200 OK
{ "colaboradorId": "Ana", "nivel": "INTERMEDIARIO", "score": 0.73, "modeloVersao": "mock-random-1.0" }

422: payload inválido (validação Pydantic)
GET /health → { "status": "UP", "modeloVersao": "mock-random-1.0" }
```

**Endpoint exposto pelo Core:** `POST /api/alunos/{alunoNome}/classificacao` → `{ alunoNome, nivel, score, modeloVersao }`. Responde 404 para aluno inexistente e 503 para serviço de ML indisponível ou resposta fora do contrato. Usa POST porque cada chamada é uma nova inferência. Nada é persistido, então não há DDL em produção.

**Como a implementação atende ao ASR-7:**

- **Serviço de ML isolado e preparado para um modelo real:** o `ml-service` aplica, em Python, a mesma ideia de porta do Core:
  - **`schemas.py`** guarda o contrato REST (Pydantic, camelCase) e o converte em `PerfilColaborador`.
  - **`domain.py`** reúne `NivelCompetencia`, `PerfilColaborador` (features) e `Predicao` (nível + score, validado entre 0 e 1).
  - **`classificadores/base.py`** define a interface `ClassificadorDeCompetencia` (ABC), com `versao` e `prever(perfil) -> Predicao`.
  - **`classificadores/aleatorio.py`** traz `ClassificadorAleatorio`, a única implementação hoje: `random.choice` + score aleatório, com gerador injetável para testes determinísticos.
  - **`classificadores/fabrica.py`** escolhe a implementação por `ML_CLASSIFICADOR` (padrão `aleatorio`). Um nome desconhecido impede a subida do serviço.
  - **`api.py`** recebe o classificador por injeção de dependência (`Depends`) e só traduz o contrato. **`main.py`** (`create_app`) cria o classificador uma única vez, na subida.

  Para usar um modelo real, basta criar uma subclasse que carrega o artefato no `__init__`, registrá-la na fábrica e definir `ML_CLASSIFICADOR`. API, contrato e Core não mudam.
- **Imagem:** o `Dockerfile` é multi-stage (`python:3.12-slim`, usuário não-root, `HEALTHCHECK`), e só a etapa `runtime` vai para os ambientes.
- **Porta no Core:** `ClassificadorDeCompetenciaPort` (pacote `service`, em termos de domínio: recebe `Aluno` e devolve `ClassificacaoDeCompetencia`). O `ClassificacaoDeCompetenciaService` só orquestra: obtém o aluno pela `AlunoPort` e chama a porta.
- **Adapter REST:** `ClassificadorMlRestAdapter` (pacote `adapter`) usa `RestClient`, com URL em `ML_SERVICE_URL` e timeout de conexão e leitura de 2 s (`ml.service.timeout-ms`). Qualquer falha (conexão, timeout, 4xx/5xx, corpo vazio, nível desconhecido) vira `ServicoExternoIndisponivelException` (pacote `shared`, neutra), que o `ApiExceptionHandler` traduz para HTTP 503.
- **Fronteira verificada no build (`ArquiteturaTest`):** a regra 5 passa a incluir `competencia.service`, que acessa o aluno só pela `AlunoPort`. A nova **regra 10** proíbe `competencia.service` e `competencia.domain` de depender de `org.springframework.web.client`, `org.springframework.http`, do pacote `adapter` e de JPA. A regra 6 (portas no pacote `service`) já cobre a porta nova.
- **Testes sem o container:**
  - `ClassificacaoDeCompetenciaServiceTest`: caso de uso com `FakeAlunoPort` e `FakeClassificadorDeCompetenciaPort`, sem Spring e sem banco.
  - `ClassificadorMlRestAdapterTest`: HTTP simulado com `MockRestServiceServer`. Cobre o contrato enviado e recebido, 5xx, 422, timeout, nível fora do contrato e corpo vazio.
  - `ClassificacaoControllerTest`: MockMvc standalone com o `ApiExceptionHandler`, cobrindo 200, 404 e 503.
  - `ml-service/tests/test_classificadores.py` (pytest): interface, determinismo com semente, as 4 classes sorteáveis, validação do score e fábrica.
  - `ml-service/tests/test_api.py` (pytest): contrato HTTP com um classificador fixo injetado (camelCase → features, health com versão do modelo, 422 sem chamar o modelo), app padrão com o aleatório e `ML_CLASSIFICADOR` inválido.
- **Pipeline CI/CD (Jenkins):**
  - O novo estágio **2c — Serviço ML (pytest)** executa `docker build --target test ml-service`. O pytest roda dentro do build, então o agente não precisa de Python, e um teste falhando reprova o estágio.
  - O estágio 5 já constrói a imagem do `ml-service` pelo Compose.
  - O estágio 7 checa também `http://ml-service:8000/health`.
  - O smoke test (estágio 8) chama `POST /api/alunos/Luan/classificacao` de ponta a ponta.
- **Docker Compose:** o `ml-service` entra nos 3 ambientes. Dev publica a porta 8000 e homol a 8001; em prod não há porta publicada, porque só o `app` o chama pela rede interna.

**Consequências e riscos aceitos:**

- **Acoplamento temporal:** com o `ml-service` fora do ar, só a classificação falha (503); os demais endpoints não dependem dele. Não há retentativa nem fallback.
- **Modelo simulado:** o resultado é aleatório e ignora as features. Ele serve só para validar a integração e o contrato, sem valor de negócio.
- **Contrato sem versionamento formal além do caminho `/v1`:** mudança incompatível no Python quebra o adapter. Os testes do adapter fixam o contrato do lado Java, e os do pytest o fixam do lado Python.
- **Sem autenticação entre serviços:** é mitigado em prod pela ausência de porta publicada.
- **Lacunas de verificação:** nesta etapa, os testes Java (`mvn clean verify`), a imagem Docker e os estágios novos da pipeline não foram executados na máquina de desenvolvimento, que não tem JDK 17 nem Docker. Só o pytest foi executado localmente (13 testes passando), além de uma chamada real ao `uvicorn` (`/health` e `POST /api/v1/classificacoes`).

## 6. Evidência da Resolução (Arquitetura C4 Model)

Diagrama de **Containers (C4 Nível 2)** com o fluxo do RF02 numerado. O `ml-service` é um container próprio, com limite de implantação separado do Core; o Core o conhece só pela porta.

```mermaid
graph TD
    aluno_p["Colaborador / Aluno<br/>[Pessoa]<br/>Solicita a classificação<br/>do seu nível de competência"]

    subgraph plataforma ["Sistema: Plataforma de Gamificação (limite do sistema)"]
        spa["Frontend Vue 3 + Vite<br/>[Container: SPA]"]

        subgraph api ["API Core<br/>[Container: Java 17 / Spring Boot - Monólito Modular]"]
            m_comp["Módulo competencia<br/>[Component]<br/>ClassificacaoController, ClassificacaoDeCompetenciaService<br/>ClassificadorDeCompetenciaPort"]
            m_adapter["ClassificadorMlRestAdapter<br/>[Component: adapter REST]<br/>RestClient, timeout 2s, falha → 503"]
            m_aluno["Módulo aluno<br/>[Component]<br/>AlunoPort: cursos e plano"]
        end

        ml["ml-service<br/>[Container: Python 3.12 / FastAPI]<br/>POST /api/v1/classificacoes<br/>Interface ClassificadorDeCompetencia<br/>Implementação atual: ClassificadorAleatorio (random.choice)"]

        db[("PostgreSQL 16<br/>[Container: Banco relacional]<br/>aluno (demais tabelas omitidas)")]
    end

    subgraph cicd ["Pipeline CI/CD (Jenkins em container)"]
        arch["Estágio 2a: ArchUnit<br/>regra 10: service sem HTTP nem adapter"]
        pyt["Estágio 2c: Serviço ML<br/>[pytest no docker build --target test]"]
        junit["Estágio 2: JUnit + JaCoCo<br/>adapter com MockRestServiceServer<br/>(sem o container Python)"]
        deploy["Estágios 5-8: build, deploy HOMOL,<br/>health (app + ml-service) e smoke"]
    end

    aluno_p -->|"Usa [HTTPS]"| spa
    spa -->|"1. POST /api/alunos/{nome}/classificacao [JSON/HTTP]"| m_comp
    m_comp -->|"2. obtém o aluno"| m_aluno
    m_aluno -->|"Lê [JDBC]"| db
    m_comp -->|"3. classifica (via porta)"| m_adapter
    m_adapter -->|"4. POST /api/v1/classificacoes [JSON/HTTP, REST síncrono]"| ml
    ml -.->|"5. { nivel, score, modeloVersao }"| m_adapter

    arch --> pyt
    pyt --> junit
    junit --> deploy
    deploy -.->|"Implanta em HOMOL"| api
    deploy -.->|"Implanta em HOMOL"| ml
```
