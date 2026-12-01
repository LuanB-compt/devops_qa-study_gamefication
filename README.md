# Gamification — AC1 DevOps & QA

Projeto da disciplina **DevOps & QA** (Engenharia de Computação), desenvolvido em ciclo **TDD (RED → GREEN → BLUE)** a partir de cenários BDD, com API REST em Spring Boot, persistência em PostgreSQL, um frontend Vue para validação manual dos endpoints e orquestração via Docker Compose.

**Integrante do grupo:**

- Juan Pedro Jerônimo Guilen, RA: 200679.
- Luan Bruno Domingues de Oliveira, RA: 210200.


## Estudo de caso — Gamificação para Engajamento de Educação Continuada

Uma plataforma vende cursos online e EAD no modelo de assinaturas. O aluno paga uma mensalidade e tem acesso a um conjunto de cursos do plano básico. A cada curso concluído com média acima de 7,0, o aluno ganha o direito de realizar mais 3 cursos. O aluno que mais escrever tópicos no fórum e ajudar outros participantes com seus comentários ganha um curso extra ao final do mês (em caso de empate, o vencedor é sorteado). Ao acumular 12 cursos, o plano do aluno passa a ser **Premium**, com voucher para participar de projetos reais durante os cursos e recebimento de 3 moedas, conversíveis em novos cursos, acumuláveis ou resgatáveis em criptomoeda.

## User Stories

User stories elaboradas. (As duas primeiras US foram elaboradas por Luan Bruno, e as duas últimas por Juan Pedro)

| Autor | ID | Persona   | Como...                          | Eu quero...                                             | Para que...                                          |
|-------|----|-----------|-----------------------------------|----------------------------------------------------------|--------------------------------------------------------|
| Luan  | 1  | ADM       | aluno curioso e esforçado         | ser recompensado pela contribuição em discussões          | adquirir mais cursos e ampliar meu conhecimento         |
| Luan  | 2  | ALUNO     | aluno de cursos                   | participar e contribuir com outros alunos                 | ajudar a compartilhar o conhecimento                    |
| Juan  | 3  | PROFESSOR | professor de curso online         | uma plataforma que reúna uma comunidade                    | melhorar a qualidade da experiência do curso            |
| Juan  | 4  | ADM       | dono da plataforma                | conectar mais alunos com mais professores                  | criar uma forte comunidade                              |

### US escolhida para desenvolvimento

**US #1** — *"Como aluno curioso e esforçado, quero ser recompensado pela contribuição em discussões, para adquirir mais cursos e ampliar meu conhecimento."*

Foi escolhida por concentrar a regra de negócio mais rica do case (apuração mensal de contribuições, critério de desempate, ganho de cursos, vínculo com assinatura/pagamento e conclusão de cursos com bônus de créditos), permitindo cobrir com profundidade o ciclo TDD e a modelagem de domínio, diferente das demais US, que são mais descritivas/qualitativas (comunidade, integração aluno-professor).

## Cenários BDD

Cenários elaborados, derivados da US #1.

**Cenário 1 — Aluno com mais contribuições ganha um curso**
- Autor: Luan
- **Given** o aluno com mais contribuições
- **When** encerra o mês
- **Then** o aluno ganha um curso

**Cenário 2 — Mensalidade não paga cancela a assinatura**
- Autor: Juan
- **Given** uma mensalidade não paga
- **And** o aluno está ativo
- **When** encerra o mês
- **And** não é realizado o pagamento
- **Then** a assinatura do aluno é cancelada

**Cenário 3 — Empate em contribuições é resolvido por sorteio**
- Autor: Luan
- **Given** um empate em contribuições de alunos
- **When** o mês encerra
- **Then** o aluno vencedor do mês é sorteado

**Cenário 4 — Conclusão de curso com média acima de 7 concede cursos bônus**
- Autor: Juan
- **Given** um aluno que finalizou um curso
- **And** está com a média acima de 7
- **When** finalizar o curso
- **Then** esse aluno ganhará mais 3 cursos

## Stack técnica

- **Java 17**
- **Spring Boot 3.3.3** (`spring-boot-starter-web`, `spring-boot-starter-data-jpa`)
- **Maven** (build e gerenciamento de dependências)
- **JUnit 5** (Jupiter, via `spring-boot-starter-test`) — testes unitários de domínio e de service, escritos no estilo Given/When/Then dos cenários BDD
- **JaCoCo 0.8.12** — cobertura de testes (100% nas classes de `domain` e 93,8% de cobertura total após o RF01)
- **H2** — dependência runtime mantida no `pom.xml` (sem uso nos perfis atuais)
- **PostgreSQL 16** — banco relacional de todos os perfis (dev, homol, prod)
- **Docker / Docker Compose** — containerização da aplicação e orquestração (3 ambientes) com PostgreSQL, pgAdmin, Prometheus e Grafana
- **Spring Actuator + Micrometer/Prometheus** — health check e métricas
- **PMD 3.26.0** — análise estática (`mvn pmd:pmd`, não bloqueante)
- **Jenkins (container)** — servidor de CI/CD
- **Vue 3 + Vite** — frontend simples, sem lógica de negócio própria, usado apenas para validar manualmente os endpoints REST via navegador
- **Node.js / NPM** — build e execução do frontend (local ou containerizado via Docker)
- **Python 3.12 + FastAPI** — serviço `ml-service` de classificação de competência (RF02), com modelo simulado; testes com **pytest**

## Arquitetura

Arquitetura modular por domínio. Cada módulo em `br.com.valueprojects.gamification` é dividido em subpacotes por responsabilidade:

- `domain` — regras de negócio puras (sem Spring/JPA)
- `vo` — value objects
- `entity` — entidades JPA
- `repository` — interfaces `JpaRepository` e adapters JPA das portas
- `service` — application services (orquestram as regras de `domain`) e portas de persistência
- `dto` — objetos de requisição/resposta da API
- `controller` — endpoints REST

Módulos:

- `aluno` — módulo base: `domain/Aluno`, `vo/Curso` (usado por `Aluno.concluirCurso`), `entity`, `repository`, `service`, `controller`, `dto`
- `curso` — conclusão de cursos (`entity`, `repository`, `service`, `controller`, `dto`); depende de `aluno`
- `assinatura` — `domain/Assinatura` + camadas de persistência/API; depende de `aluno`
- `contribuicao` — `domain/Contribuicao`, `domain/MesDeContribuicoes` + camadas de persistência/API (ranking e vencedor); depende de `aluno`
- `evento` — módulo neutro da outbox transacional: `domain/EventoDeDominio`, `OutboxPublisher`, `OutboxDispatcher`, `ProcessadorDeEvento` e o adapter JPA da tabela `evento_outbox`
- `notificacao` — consumidor do evento `CURSO_CONCLUIDO`: `NotificacaoCursoConcluidoConsumidor`, `EmailPort` e `LogEmailAdapter` (e-mail simulado no log)
- `competencia` — RF02: classificação do nível de competência do aluno. `domain/NivelCompetencia`, porta `ClassificadorDeCompetenciaPort` e adapter REST (`adapter/ClassificadorMlRestAdapter`) que chama o `ml-service` (Python); depende de `aluno` (via `AlunoPort`)
- `colaborador` — RF01: cadastro e consulta de colaboradores. `domain/Colaborador` (matrícula única, e-mail válido), porta `ColaboradorPort`, adapter `ColaboradorJpaAdapter` (tabela `colaborador`). Independente de `aluno` e dos módulos de IA ([ADR-006](docs/arquitetura/ADR_RF01.md))
- `catalogo` — RF01: catálogo de cursos. `domain/CursoCatalogo` (código único, carga horária), porta `CursoCatalogoPort`, adapter `CursoCatalogoJpaAdapter` (tabela própria `curso_catalogo`, separada da tabela `curso` da gamificação)
- `shared` — componentes transversais (`ApiExceptionHandler`, `RecursoNaoEncontradoException`, `RecursoDuplicadoException`, `ServicoExternoIndisponivelException`)

### Serviço de ML (`ml-service/`)

Serviço Python (FastAPI) que classifica o nível de competência: `INICIANTE`, `INTERMEDIARIO`, `AVANCADO` ou `ESPECIALISTA`. O modelo é **simulado** (`random.choice` + score aleatório): nenhum modelo é treinado ou carregado. Contrato e decisão em [ADR-005](docs/arquitetura/ADR_RF02.md).

| Método | Endpoint                   | Descrição |
|--------|----------------------------|-----------|
| POST   | `/api/v1/classificacoes`   | Recebe `{colaboradorId, cursosConcluidos, premium}` e devolve `{colaboradorId, nivel, score, modeloVersao}` |
| GET    | `/health`                  | `{"status":"UP","modeloVersao":"..."}` |

Estrutura (`ml-service/app/`):

- `schemas.py`: contrato REST (Pydantic)
- `domain.py`: `NivelCompetencia`, `PerfilColaborador` (features) e `Predicao`
- `classificadores/base.py`: interface `ClassificadorDeCompetencia` (`versao`, `prever`)
- `classificadores/aleatorio.py`: `ClassificadorAleatorio`, o modelo simulado atual
- `classificadores/fabrica.py`: escolhe a implementação pela variável `ML_CLASSIFICADOR` (padrão `aleatorio`)
- `api.py` / `main.py`: rotas com o classificador injetado (`Depends`) e `create_app`

Para usar um modelo real: criar uma subclasse de `ClassificadorDeCompetencia` que carrega o artefato no `__init__`, registrá-la em `fabrica.py` e definir `ML_CLASSIFICADOR`. O contrato REST e o Core não mudam.

```bash
# testes do serviço Python (sem instalar Python, como na pipeline)
docker build --target test ml-service

# ou localmente
cd ml-service && pip install -r requirements-dev.txt && pytest
```

**Regras de arquitetura verificadas no build** (`ArquiteturaTest`, ArchUnit; estágio 2a do Jenkins): módulos sem ciclos; `domain` sem Spring/JPA; `entity`/`repository` de um módulo não são acessados por outro; services de `curso`, `assinatura`, `contribuicao`, `colaborador` e `catalogo` não conhecem JPA; os de `curso`, `assinatura`, `contribuicao` e `competencia` acessam o aluno só pela `AlunoPort`; portas ficam no pacote `service`; `colaborador` e `catalogo` só dependem de si mesmos e do `shared` (regra 11: o cadastro não conhece a IA nem a gamificação). Exceção conhecida e documentada no teste: `AlunoEntity` (dívida técnica, hoje restrita aos adapters e às associações JPA).

As decisões arquiteturais, a matriz de ASRs e as evidências estão em [docs/arquitetura](docs/arquitetura/README.md).

> Banco com `ddl-auto=validate` (prod): antes do deploy, aplicar `scripts/sql/evento_outbox.sql` (tabela da outbox de eventos), `scripts/sql/colaborador_catalogo.sql` (tabelas `colaborador` e `curso_catalogo`, RF01) e criar em `mes_de_contribuicoes` as colunas `encerrado boolean not null default false` e `vencedor_id bigint null references aluno(id)`.

As classes de regra de negócio pura (`Aluno`, `Assinatura`, `Contribuicao`, `MesDeContribuicoes`) e o value object `Curso` são 100% cobertos por testes (fase BLUE do TDD).

### Frontend (`frontend/`)

SPA Vue 3 + Vite simples, criada apenas para testar e validar manualmente as funcionalidades expostas pela API, com base nos cenários de `context/bdd.md`. Não contém lógica de negócio — cada aba consome diretamente um grupo de endpoints da API:

- `src/api.js` — funções de acesso à API (`BASE_URL = '/api'`, repassado ao backend via proxy do Vite)
- `src/components/AlunosTab.vue` — lista alunos cadastrados
- `src/components/MesesTab.vue` — registra contribuições, consulta ranking e encerra o mês (apuração do vencedor)
- `src/components/AssinaturasTab.vue` — cria assinatura, registra pagamento e encerra/cancela assinatura
- `src/components/CursosTab.vue` — registra conclusão de curso pelo aluno
- `src/components/ColaboradoresTab.vue` — RF01: cadastra, lista e consulta colaboradores por id
- `src/components/CatalogoTab.vue` — RF01: cadastra, lista e consulta cursos do catálogo por id

### Endpoints principais

| Método | Endpoint                                    | Descrição                                  |
|--------|----------------------------------------------|---------------------------------------------|
| GET    | `/api/alunos`                                 | Lista os alunos                              |
| GET    | `/api/alunos/{nome}`                          | Consulta um aluno                            |
| POST   | `/api/alunos/{alunoNome}/cursos`               | Registra conclusão de curso pelo aluno       |
| POST   | `/api/assinaturas/{alunoNome}`                 | Cria assinatura do aluno                     |
| GET    | `/api/assinaturas/{alunoNome}`                 | Consulta assinatura do aluno                 |
| POST   | `/api/assinaturas/{alunoNome}/pagamento`       | Registra pagamento da mensalidade            |
| POST   | `/api/assinaturas/{alunoNome}/encerrar`        | Encerra/cancela a assinatura                 |
| POST   | `/api/meses/{descricao}/contribuicoes`         | Registra contribuição do aluno no mês        |
| GET    | `/api/meses/{descricao}/ranking`               | Consulta o ranking do mês: uma linha por aluno, com `pontos` (soma dos pesos), em ordem decrescente |
| POST   | `/api/alunos/{alunoNome}/classificacao`        | RF02: classifica o nível de competência do aluno pelo `ml-service`. 404 se o aluno não existir; 503 se o serviço de ML estiver indisponível (timeout de 2 s) |
| POST   | `/api/meses/{descricao}/encerrar`              | Apura o vencedor do mês pela soma dos pesos (com sorteio em empate). Idempotente: o mês é apurado uma única vez; chamadas seguintes devolvem o mesmo vencedor sem novo curso. Mês encerrado não aceita novas contribuições (409) |
| POST   | `/api/colaboradores`                           | RF01: cadastra colaborador `{matricula, nome, email, cargo?}`. 201 + `Location`; 400 dados inválidos; 409 matrícula repetida |
| GET    | `/api/colaboradores`                           | RF01: lista os colaboradores (ordem de cadastro) |
| GET    | `/api/colaboradores/{id}`                      | RF01: consulta um colaborador. 404 se não existir |
| POST   | `/api/catalogo/cursos`                         | RF01: cadastra curso `{codigo, titulo, descricao?, cargaHoraria}`. 201 + `Location`; 400 dados inválidos; 409 código repetido |
| GET    | `/api/catalogo/cursos`                         | RF01: lista o catálogo de cursos (ordem de cadastro) |
| GET    | `/api/catalogo/cursos/{id}`                    | RF01: consulta um curso do catálogo. 404 se não existir |

## Arquitetura — C4 Model

Documentação da arquitetura nos quatro níveis do C4 (Contexto, Containers, Componentes e Código), mais um diagrama dinâmico do fluxo de conclusão de curso. As decisões que levaram a este desenho estão nos ADRs em [docs/arquitetura](docs/arquitetura/README.md): [ADR-001](docs/arquitetura/ADR_desafio1.md) (monólito modular), [ADR-002](docs/arquitetura/ADR_desafio2.md) (Ports & Adapters), [ADR-004](docs/arquitetura/ADR_desafio4.md) (Transactional Outbox), [ADR-005](docs/arquitetura/ADR_RF02.md) (serviço de ML) e [ADR-006](docs/arquitetura/ADR_RF01.md) (cadastro de colaboradores e cursos, com C4 de componentes próprio).

**Legenda das comunicações:** `[síncrono]` = chamada que aguarda a resposta (REST/JSON, JDBC, chamada em memória); `[assíncrono]` = entrega desacoplada depois do commit (outbox + dispatcher agendado).

### Nível 1 — Contexto do Sistema

Quem usa a plataforma e com quais sistemas externos ela se relaciona.

```mermaid
graph TD
    aluno["Aluno<br/>[Pessoa]<br/>Contribui no fórum, conclui cursos,<br/>paga a mensalidade e recebe notificações"]
    adm["Administrador da plataforma<br/>[Pessoa]<br/>Encerra o mês, gerencia assinaturas<br/>e acompanha o ranking"]
    dev["Equipe de desenvolvimento<br/>[Pessoa]<br/>Faz commits via branch e pull request"]

    sistema["Plataforma de Gamificação<br/>para Educação Continuada<br/>[Sistema de software]<br/>Ranking mensal, conquistas (+3 cursos, Premium),<br/>assinaturas e notificações"]

    email["Provedor de E-mail<br/>[Sistema externo]<br/>Hoje simulado pelo LogEmailAdapter"]
    github["GitHub<br/>[Sistema externo]<br/>Repositório de código-fonte"]
    jenkins["Jenkins<br/>[Sistema externo de CI/CD]<br/>Testes, qualidade e deploy em HOMOL"]

    aluno -->|"Usa via navegador [HTTP]"| sistema
    adm -->|"Usa via navegador [HTTP]"| sistema
    sistema -->|"Envia e-mail de curso concluído [assíncrono]"| email
    email -.->|"Notifica"| aluno
    dev -->|"git push / pull request"| github
    jenkins -->|"Checkout do código"| github
    jenkins -->|"Build, testes e deploy em HOMOL"| sistema
```

### Nível 2 — Containers

Cada container corresponde a um serviço do `docker-compose.yml` (sobe tudo com `docker compose up --build`).

```mermaid
graph TD
    aluno["Aluno / Administrador<br/>[Pessoa]"]
    email["Provedor de E-mail<br/>[Sistema externo]<br/>Simulado pelo LogEmailAdapter"]

    subgraph plataforma ["Plataforma de Gamificação (limite do sistema)"]
        spa["Frontend<br/>[Container: Vue 3 + Vite, :5173]<br/>Abas Alunos, Meses, Assinaturas e Cursos;<br/>repassa /api para a API (proxy do Vite)"]
        api["API Core<br/>[Container: Java 17 / Spring Boot 3.3.3, :8080]<br/>Monólito modular: aluno, curso, assinatura,<br/>contribuicao, evento, notificacao, shared"]
        db[("PostgreSQL 16<br/>[Container: banco relacional, :5432]<br/>aluno, curso, assinatura, contribuicao,<br/>mes_de_contribuicoes, evento_outbox")]
        pgadmin["pgAdmin 4<br/>[Container: administração do banco, :5050]"]
    end

    subgraph obs ["Observabilidade"]
        prom["Prometheus<br/>[Container, :9090]<br/>Coleta /actuator/prometheus<br/>(inclui métricas da outbox)"]
        graf["Grafana<br/>[Container, :3000]<br/>Dashboards"]
    end

    aluno -->|"Usa [HTTP]"| spa
    spa -->|"REST/JSON /api/... [síncrono]"| api
    api -->|"Lê/grava via JPA [JDBC, síncrono]"| db
    api -->|"Dispatcher da outbox entrega o e-mail<br/>após o commit [assíncrono]"| email
    pgadmin -->|"Consulta [SQL]"| db
    prom -->|"Scrape a cada 15 s [HTTP]"| api
    graf -->|"Consulta [PromQL]"| prom
```

| Container | Tecnologia | Porta (host) | Responsabilidade |
|---|---|---|---|
| `frontend` | Vue 3 + Vite (Node 20) | 5173 | Interface para validar os endpoints; sem regra de negócio |
| `app` | Java 17, Spring Boot 3.3.3, JPA, Actuator | 8080 | API REST e todas as regras de negócio (monólito modular) |
| `postgres` | PostgreSQL 16 | 5432 | Persistência, incluindo a tabela `evento_outbox` |
| `pgadmin` | pgAdmin 4 | 5050 | Administração do banco (`admin@admin.com` / `admin`) |
| `prometheus` | Prometheus | 9090 | Coleta de métricas da API |
| `grafana` | Grafana | 3000 | Dashboards (`admin` / `admin`) |

### Nível 3 — Componentes da API Core

#### 3a. Módulos de negócio (Ports & Adapters seletivo — ADR-002)

Todos os módulos seguem o mesmo desenho: o controller chama o service; o service orquestra o domínio e acessa a persistência **somente por portas**; os adapters JPA implementam as portas. As setas pontilhadas indicam "implementa".

```mermaid
graph TD
    spa["Frontend Vue 3<br/>[Container]"]
    db[("PostgreSQL 16<br/>[Container]")]

    subgraph core ["API Core [Container: Spring Boot]"]
        subgraph m_contrib ["Módulo contribuicao"]
            c_ctrl["MesDeContribuicoesController<br/>[REST]"]
            c_svc["MesDeContribuicoesService<br/>[application service]"]
            c_port["MesDeContribuicoesPort<br/>[porta]"]
            c_dom["MesDeContribuicoes, Contribuicao,<br/>Sorteador, PosicaoRanking<br/>[domínio]"]
            c_adp["MesDeContribuicoesJpaAdapter<br/>[adapter, SELECT FOR UPDATE]"]
        end

        subgraph m_curso ["Módulo curso"]
            k_ctrl["CursoController<br/>[REST]"]
            k_svc["CursoService<br/>[application service, @Transactional]"]
            k_port["CursoPort<br/>[porta]"]
            k_adp["CursoJpaAdapter<br/>[adapter]"]
        end

        subgraph m_assin ["Módulo assinatura"]
            s_ctrl["AssinaturaController<br/>[REST]"]
            s_svc["AssinaturaService<br/>[application service]"]
            s_port["AssinaturaPort<br/>[porta]"]
            s_dom["Assinatura<br/>[domínio]"]
            s_adp["AssinaturaJpaAdapter<br/>[adapter]"]
        end

        subgraph m_aluno ["Módulo aluno (módulo base)"]
            a_ctrl["AlunoController<br/>[REST]"]
            a_port["AlunoPort<br/>[porta]"]
            a_svc["AlunoService<br/>[implementa a porta]"]
            a_dom["Aluno, Curso (VO), ConclusaoDeCurso<br/>[domínio: +3 cursos, Premium com 12]"]
        end

        shared["ApiExceptionHandler,<br/>RecursoNaoEncontradoException<br/>[shared]"]
        pub["EventoPublisherPort<br/>[porta do módulo evento]"]
    end

    spa -->|"REST/JSON"| c_ctrl
    spa -->|"REST/JSON"| k_ctrl
    spa -->|"REST/JSON"| s_ctrl
    spa -->|"REST/JSON"| a_ctrl

    c_ctrl --> c_svc
    c_svc --> c_port
    c_svc --> c_dom
    c_svc --> a_port
    c_adp -.-> c_port

    k_ctrl --> k_svc
    k_svc --> k_port
    k_svc --> a_port
    k_svc -->|"publica CURSO_CONCLUIDO"| pub
    k_adp -.-> k_port

    s_ctrl --> s_svc
    s_svc --> s_port
    s_svc --> s_dom
    s_svc --> a_port
    s_adp -.-> s_port

    a_ctrl --> a_svc
    a_svc -.-> a_port
    a_svc --> a_dom
    c_dom --> a_dom
    s_dom --> a_dom

    c_adp -->|"JDBC"| db
    k_adp -->|"JDBC"| db
    s_adp -->|"JDBC"| db
    a_svc -->|"JDBC"| db
    core -.-> shared
```

#### 3b. Eventos e notificação (Transactional Outbox — ADR-004)

```mermaid
graph TD
    k_svc["CursoService<br/>[módulo curso: produtor]"]
    db[("PostgreSQL 16<br/>tabela evento_outbox")]
    email["Provedor de E-mail<br/>[Sistema externo]"]
    prom["Prometheus<br/>[Container]"]

    subgraph m_evento ["Módulo evento (neutro)"]
        pubport["EventoPublisherPort<br/>[porta]"]
        pub["OutboxPublisher<br/>[Propagation.MANDATORY:<br/>só publica dentro da transação]"]
        disp["OutboxDispatcher<br/>[@Scheduled, a cada 5 s, lote de 50]"]
        proc["ProcessadorDeEvento<br/>[1 evento por transação,<br/>FOR UPDATE, backoff 30 s → 240 s]"]
        evport["EventoPort<br/>[porta]"]
        evadp["EventoJpaAdapter<br/>[adapter]"]
        consport["EventoConsumidorPort<br/>[porta]"]
        evdom["EventoDeDominio<br/>[domínio: PENDENTE, ENVIADO, FALHOU]"]
    end

    subgraph m_notif ["Módulo notificacao (consumidor)"]
        cons["NotificacaoCursoConcluidoConsumidor"]
        emailport["EmailPort<br/>[porta]"]
        logadp["LogEmailAdapter<br/>[adapter: escreve no log]"]
    end

    k_svc -->|"publicar(tipo, payload)<br/>mesma transação [síncrono]"| pubport
    pub -.-> pubport
    pub --> evport
    evadp -.-> evport
    evadp -->|"INSERT no mesmo commit"| db
    disp -->|"ids prontos para entrega [assíncrono]"| proc
    proc --> evport
    proc --> evdom
    proc -->|"entrega"| consport
    cons -.-> consport
    cons --> emailport
    logadp -.-> emailport
    logadp -->|"Message-ID = id do evento"| email
    prom -->|"outbox_eventos_pendentes,<br/>outbox_eventos_falhos,<br/>outbox_eventos_processados_total"| disp
```

### Nível 4 — Código (domínio)

Classes de domínio puro (sem Spring/JPA, regra verificada pelo `ArquiteturaTest`), com 100% de cobertura de testes.

```mermaid
classDiagram
    class Aluno {
        -String nome
        -int cursosConcluidos
        -int moedas
        -Plano plano
        +ganharCurso()
        +concluirCurso(Curso curso, double media) ConclusaoDeCurso
        -promoverSeAtingiuDozeCursos() boolean
    }
    class Plano {
        <<enumeration>>
        BASICO
        PREMIUM
    }
    class Curso {
        <<value object>>
        -String nome
    }
    class ConclusaoDeCurso {
        <<record>>
        cursoNome
        media
        cursosGanhos
    }
    class Assinatura {
        -Aluno aluno
        -boolean ativa
        -boolean pagamentoRealizado
        +registrarPagamento()
        +encerrarMes()
    }
    class Contribuicao {
        -Aluno aluno
        -double peso
    }
    class MesDeContribuicoes {
        -String descricao
        -List~Contribuicao~ contribuicoes
        -Sorteador sorteador
        -boolean encerrado
        -Aluno vencedor
        +registrar(Contribuicao) boolean
        +ranking() List~PosicaoRanking~
        +apurarVencedor() Aluno
        +encerrar() Aluno
        +restaurar(...)$ MesDeContribuicoes
    }
    class Sorteador {
        <<interface>>
        +sortear(int limite) int
        +aleatorio()$ Sorteador
    }
    class PosicaoRanking {
        <<record>>
        Aluno aluno
        double pontos
    }
    class CursoConcluido {
        <<record>>
        alunoNome
        cursoNome
        media
        cursosGanhos
        +de(Aluno, ConclusaoDeCurso)$ CursoConcluido
    }
    class EventoDeDominio {
        -UUID id
        -String tipo
        -String payload
        -Status status
        -int tentativas
        -Instant proximaTentativaEm
        +novo(tipo, payload, agora)$ EventoDeDominio
        +estaProntoParaEntrega(Instant) boolean
        +marcarEnviado()
        +registrarFalha(String erro, Instant agora)
    }

    Aluno --> Plano
    Aluno ..> Curso : usa
    Aluno ..> ConclusaoDeCurso : cria
    Assinatura --> Aluno
    Contribuicao --> Aluno
    MesDeContribuicoes "1" o-- "*" Contribuicao
    MesDeContribuicoes --> Sorteador
    MesDeContribuicoes ..> PosicaoRanking : cria
    MesDeContribuicoes --> Aluno : vencedor
    CursoConcluido ..> ConclusaoDeCurso : montado a partir de
```

### Diagrama dinâmico — Conclusão de curso (síncrono + assíncrono)

A resposta ao aluno é **síncrona** (REST): conclusão, recompensa e evento são gravados no mesmo commit. A notificação é **assíncrona**: o dispatcher entrega o evento depois do commit, sem que uma falha no e-mail desfaça a conclusão.

```mermaid
sequenceDiagram
    actor Aluno
    participant SPA as Frontend Vue
    participant Ctrl as CursoController
    participant Svc as CursoService
    participant Dom as Aluno (domínio)
    participant Pub as OutboxPublisher
    participant DB as PostgreSQL
    participant Disp as OutboxDispatcher
    participant Notif as NotificacaoCursoConcluidoConsumidor
    participant Mail as Provedor de E-mail

    Aluno->>SPA: Conclui curso (média)
    SPA->>Ctrl: POST /api/alunos/{nome}/cursos
    Ctrl->>Svc: concluirCurso(alunoNome, cursoNome, media)
    Note over Svc,DB: @Transactional (síncrono)
    Svc->>Dom: concluirCurso(curso, media)
    Dom-->>Svc: ConclusaoDeCurso (+3 cursos / Premium)
    Svc->>Pub: publicar(CURSO_CONCLUIDO)
    Pub->>DB: INSERT evento_outbox (PENDENTE)
    Svc->>DB: COMMIT (aluno + recompensa + evento)
    Ctrl-->>SPA: 200 + AlunoResponse (resposta imediata)
    Note over Disp,Mail: Depois do commit (assíncrono, a cada 5 s)
    Disp->>DB: busca pendentes (SELECT FOR UPDATE)
    Disp->>Notif: entrega o evento
    Notif->>Mail: envia e-mail (Message-ID = id do evento)
    alt sucesso
        Disp->>DB: status ENVIADO
    else falha
        Disp->>DB: reagenda com backoff (5ª falha: FALHOU)
    end
```

## Como rodar os testes com cobertura

```bash
# roda os testes unitários (domain + service)
mvn test

# roda os testes e gera o relatório JaCoCo
mvn verify
```

O relatório de cobertura fica em `target/site/jacoco/index.html` (abrir no navegador).

## Ambientes e perfis

O projeto tem 3 ambientes, cada um com um perfil Spring (`application-<perfil>.properties`) e um arquivo Docker Compose próprio. O perfil é escolhido por `SPRING_PROFILES_ACTIVE` (padrão: `dev`).

| Ambiente | Perfil  | Compose                   | Banco                  | App    | ML      | Frontend | Postgres | pgAdmin | Prometheus | Grafana |
|----------|---------|---------------------------|------------------------|--------|---------|----------|----------|---------|------------|---------|
| dev      | `dev`   | `docker-compose.dev.yml`  | `gamificationdb_dev`   | 8080   | 8000    | 5173     | 5432     | 5050    | —          | —       |
| homol    | `homol` | `docker-compose.homol.yml`| `gamificationdb_homol` | 8081   | 8001    | 5174     | 5433     | 5051    | 9091       | 3001    |
| prod     | `prod`  | `docker-compose.prod.yml` | `gamificationdb_prod`  | 8082   | interno | 5175     | —        | —       | 9092       | 3002    |

- O `app` encontra o serviço de ML por `ML_SERVICE_URL` (padrão `http://localhost:8000`; nos Compose, `http://ml-service:8000`). Em prod o `ml-service` não publica porta.

- **homol** é o ambiente usado pelo pipeline Jenkins.
- **prod** exige `DB_PASSWORD` no ambiente (sem valor padrão) e usa `ddl-auto=validate`: o schema precisa existir antes de subir a aplicação.
- Actuator exposto em `/actuator/health`, `/actuator/info` e `/actuator/prometheus`.

## Como rodar localmente (sem Docker para a app)

Os perfis usam PostgreSQL. Suba apenas o banco do ambiente dev e rode a aplicação:

```bash
docker compose -f docker-compose.dev.yml up -d postgres
mvn spring-boot:run
```

- Aplicação: `http://localhost:8080`
- Variáveis aceitas pelo perfil `dev` (com padrão): `DB_URL` (`jdbc:postgresql://localhost:5432/gamificationdb_dev`), `DB_USER` (`postgres`), `DB_PASSWORD` (`postgres`).

### Frontend (sem Docker)

Com o backend rodando em `http://localhost:8080`, em outro terminal:

```bash
cd frontend
npm install
npm run dev
```

- Frontend: `http://localhost:5173`
- As chamadas para `/api` são redirecionadas pelo proxy do Vite (`vite.config.js`) para `http://localhost:8080`

## Como rodar via Docker Compose

### Execução padrão (comando único)

Na raiz do projeto, com o Docker em execução:

```bash
docker compose up --build
```

Esse comando usa o `docker-compose.yml` da raiz e sobe a aplicação completa: **app** (perfil `dev`), **postgres**, **pgadmin**, **frontend**, **prometheus** e **grafana**. As tabelas, incluindo a `evento_outbox`, são criadas automaticamente (`ddl-auto=update`).

| Serviço | URL |
|---|---|
| Frontend | http://localhost:5173 |
| API | http://localhost:8080/api/alunos |
| Health check | http://localhost:8080/actuator/health |
| pgAdmin | http://localhost:5050 (`admin@admin.com` / `admin`; host `postgres`, porta `5432`) |
| Prometheus | http://localhost:9090 |
| Grafana | http://localhost:3000 (`admin` / `admin`) |

As portas 8080, 5173, 5432, 5050, 9090 e 3000 precisam estar livres. Para encerrar: `Ctrl+C` (ou `docker compose down -v` para remover também os volumes).

### Ambientes do pipeline (dev, homol, prod)

```bash
# dev
docker compose -f docker-compose.dev.yml up --build

# homol
docker compose -f docker-compose.homol.yml up -d --build

# prod (senha obrigatória)
DB_PASSWORD=<senha> docker compose -f docker-compose.prod.yml up -d --build
```

O ambiente dev sobe 5 serviços: **app** (`:8080`), **ml-service** (`:8000`, FastAPI, docs em `/docs`), **postgres** (`:5432`), **pgadmin** (`:5050`, login `admin@admin.com` / `admin`) e **frontend** Vue (`:5173`, `npm run dev` no container, código montado como volume com hot reload). Homol e prod adicionam **prometheus** e **grafana** (login `admin` / `admin`); prod não tem pgAdmin.

Credenciais do PostgreSQL em dev/homol: usuário `postgres`, senha `postgres`. No pgAdmin, use host `postgres` (nome do serviço), porta `5432`.

Para encerrar e remover os volumes de um ambiente:

```bash
docker compose -f docker-compose.dev.yml down -v
```

## Jenkins (container)

```bash
docker compose -f docker-compose.jenkins.yml up -d --build
docker exec jenkins cat /var/jenkins_home/secrets/initialAdminPassword
```

- Jenkins: `http://localhost:8180` (agente na porta 50000)
- A imagem (`jenkins/Dockerfile`) inclui docker-cli + compose plugin, Maven e curl; os plugins estão em `jenkins/plugins.txt`.
- O container usa o socket Docker do host (`/var/run/docker.sock`) para subir o ambiente homol.
- O job faz checkout direto do GitHub (branch `dev`); o Cypress/E2E está fora da pipeline (melhoria futura).

### CI/CD com Jenkins

1. Suba o Jenkins (comando acima), abra `http://localhost:8180`, informe a senha inicial, instale os plugins sugeridos e crie o usuário administrador.
2. Crie um job **Pipeline** com *Pipeline script from SCM* (Git, `Jenkinsfile` na raiz) apontando para o repositório do projeto e execute **Build Now**.
3. Stages: Checkout → Regras de Arquitetura (2a) → Consistência Transacional (2b) → Serviço ML com pytest (2c, `docker build --target test ml-service`) → JUnit + JaCoCo → PMD → Package → Build dos containers → Deploy HOMOL → Health check (app e ml-service) → Smoke test (inclui a classificação) → Observabilidade. JaCoCo e PMD ficam arquivados no build.
4. Ambiente HOMOL após o deploy: API `http://localhost:8081`, serviço ML `http://localhost:8001`, frontend `http://localhost:5174`, Prometheus `http://localhost:9091`, Grafana `http://localhost:3001` (admin/admin), pgAdmin `http://localhost:5051`.

## Evidências

Prints coletados durante o ciclo TDD e a validação dos bancos H2/PostgreSQL.

### RED — testes de domínio falhando (camada domain)

![Terminal RED](docs/images/terminal_red.png)

### GREEN — testes passando (camada domain)

![Terminal GREEN](docs/images/terminal_green.png)
![Relatório JaCoCo GREEN](docs/images/jacoco_report_green.png)

### BLUE — refino e cobertura (camada domain)

![Terminal BLUE](docs/images/terminal_blue.png)
![Relatório JaCoCo BLUE 1](docs/images/jacoco_report1_blue.png)
![Relatório JaCoCo BLUE 2](docs/images/jacoco_report2_blue.png)

### Bancos H2 e PostgreSQL

![Console H2](docs/images/db_h2.png)
![PostgreSQL via pgAdmin](docs/images/db_postgres.png)

### Frontend validando a API

![Frontend Vue](docs/images/frontend.png)
