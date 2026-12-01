# ADR-006: Módulos `colaborador` e `catalogo` no Monólito Modular, Isolados dos Componentes de IA, para o Cadastro e a Consulta

| Campo | Valor |
|---|---|
| **Status** | Aceito |
| **Data** | 2026-11-30 |
| **Decisor** | Tech Lead (equipe: Luan Bruno Domingues de Oliveira, Juan Pedro Jerônimo Guilen) |
| **Escopo** | Estudo de caso da AF ([contexto](../contexto/AF_Facens_v3.md)) — RF01: cadastro e consulta de colaboradores e cursos |
| **Relacionado a** | [ADR-001](ADR_desafio1.md) (Monólito Modular), [ADR-002](ADR_desafio2.md) (Ports & Adapters), [ADR-005](ADR_RF02.md) (serviço de ML) |
| **Rastreabilidade** | RF → RNF → ASR + RPC → Alternativas → ADR → C4 → Evidência |

## 1. Contexto

O RF01 pede o cadastro e a consulta de **colaboradores** e de **cursos**. A análise do código mostrou que:

- **Não havia cadastro de cursos.** O módulo `curso` só registra a *conclusão* de um curso pelo aluno. A tabela `curso` guarda apenas o nome, gravado automaticamente na primeira conclusão (`CursoPort.buscarOuRegistrar`). `aluno.vo.Curso` é um VO sem identidade.
- **Não havia o conceito de colaborador.** O ADR-005 usou o `Aluno` da gamificação como o "colaborador" do RF02, já que as features do classificador são cursos concluídos e plano.
- O case pede que os componentes de IA evoluam **sem comprometer o cadastro e a consulta** (RNF04), com custo compatível com uma equipe pequena (RNF05).

## 2. Requisitos e Restrições

- **RF (Requisito Funcional):**
  - **RF01 — Cadastro e consulta:** cadastrar, listar e consultar por id colaboradores e cursos do catálogo.
- **RNFs ligados ao RF01:**
  - **RNF04 — Evolução independente da IA:** ML, RAG e agentes mudam sem afetar cadastro e consulta.
  - **RNF05 — Custo operacional:** nenhum container, banco ou pipeline novo para um CRUD.
  - **RNF03 — Dados pessoais:** e-mail e nome do colaborador são dados pessoais (tratado aqui só em parte; ver consequências).
- **RPCs (Restrições e Premissas):**
  - Core em Java 17 / Spring Boot, monólito modular (ADR-001) e services dependendo de portas (ADR-002).
  - **Decisão do Tech Lead:** `Colaborador` é uma **entidade independente** de `Aluno`, e o catálogo de cursos é um **módulo separado** de `curso`.
  - Produção usa `ddl-auto=validate` sem Flyway: tabela nova exige DDL manual. **Nenhuma tabela existente pode mudar.**
  - Não quebrar a implementação anterior (RF02). Os 139 testes existentes devem continuar passando.
  - Sem dependência nova no `pom.xml`: não há `spring-boot-starter-validation`, e as validações ficam no domínio.

## 3. ASRs (Architecturally Significant Requirements)

Foi priorizado **um** ASR:

| ASR | Por que é arquiteturalmente significativo | O que altera | Cenário de qualidade |
|---|---|---|---|
| **ASR-8 — Isolamento do núcleo de cadastro** (RNF04) | Cadastro e consulta são a parte estável e sempre disponível da plataforma. Se dependessem da IA, uma mudança ou queda do ML/RAG/agentes os comprometeria. | **Estrutura e dependências:** `colaborador` e `catalogo` só dependem de si mesmos e do `shared`, e o cadastro não chama nenhum serviço externo. | Com o `ml-service` fora do ar, cadastrar e consultar seguem respondendo. Se `colaborador` ou `catalogo` importarem `competencia`, `aluno` ou outro módulo, o ArchUnit reprova o build. |

Ficaram fora, por decisão consciente:

- **Testabilidade:** é qualidade de apoio. Segue o mesmo desenho do ADR-002 (fake, contrato e JPA).
- **Desempenho (RNF01):** trata da classificação, não do cadastro. Paginação da listagem fica como evolução.

## 4. Alternativas e Trade-offs

| Alternativa | Pontos positivos | Pontos negativos | Veredito |
|---|---|---|---|
| **A. Reaproveitar `Aluno` como colaborador e a tabela `curso` como catálogo** | Nenhuma tabela nova; o RF02 já classifica o `Aluno`. | `Aluno` carrega regras de gamificação (cursos, moedas, Premium) que não são de cadastro; a chave é o nome. Ampliar `curso` exige mudar a tabela em prod (`validate`) e mistura catálogo com a conclusão, que cria cursos implicitamente. | Descartada |
| **B. Módulos novos `colaborador` e `catalogo` no monólito, com Ports & Adapters** | Tabelas novas, sem alterar as existentes; mesmo padrão e mesma pipeline; isolamento verificável no build; custo operacional zero. | Dois conceitos parecidos convivem (`Aluno` × `Colaborador`, `curso` × `curso_catalogo`); DDL manual em prod; mais classes de mapeamento. | **Escolhida** |
| **C. Microsserviço de cadastro** | Deploy e escala independentes. | Mais um container, banco, pipeline e contrato para um CRUD; contraria o RNF05 e o ADR-001. A independência que o RNF04 pede é da IA em relação ao cadastro, e ela já é atendida pelo ML em container próprio (ADR-005). | Descartada |

## 5. Decisão do Tech Lead

**Adotamos dois módulos novos no monólito modular, `colaborador` e `catalogo`, com o mesmo desenho Ports & Adapters dos demais e isolados por regra de build dos módulos de IA e de gamificação (alternativa B).**

**Endpoints:**

| Método | Endpoint | Sucesso | Erros |
|---|---|---|---|
| POST | `/api/colaboradores` | 201 + `Location` | 400 (dados inválidos), 409 (matrícula repetida) |
| GET | `/api/colaboradores` | 200 (ordem de cadastro) | — |
| GET | `/api/colaboradores/{id}` | 200 | 404, 400 (id não numérico) |
| POST | `/api/catalogo/cursos` | 201 + `Location` | 400, 409 (código repetido) |
| GET | `/api/catalogo/cursos` | 200 (ordem de cadastro) | — |
| GET | `/api/catalogo/cursos/{id}` | 200 | 404, 400 |

```http
POST /api/colaboradores
{ "matricula": "M-001", "nome": "Ana Souza", "email": "ana@empresa.com", "cargo": "Analista" }

POST /api/catalogo/cursos
{ "codigo": "JAVA-01", "titulo": "Java Básico", "descricao": "Introdução", "cargaHoraria": 40 }
```

**Como a implementação atende ao ASR-8:**

- **Regras no domínio puro (ADR-002):**
  - `Colaborador`: matrícula, nome e e-mail obrigatórios, e-mail válido e normalizado em minúsculas, cargo opcional, tamanhos máximos.
  - `CursoCatalogo`: código em maiúsculas com letras, números e hífen; título obrigatório; carga horária maior que zero.
  - Os dois objetos nunca existem em estado inválido, e a identidade de negócio (matrícula, código) define a igualdade.
- **Services como orquestradores:** `ColaboradorService` e `CursoCatalogoService` validam pelo domínio, checam duplicidade pela porta e salvam. Não conhecem JPA (a regra 4 do ArchUnit passou a incluí-los).
- **Portas e adapters:**
  - As portas `ColaboradorPort` e `CursoCatalogoPort` ficam no pacote `service`, e os adapters `ColaboradorJpaAdapter` e `CursoCatalogoJpaAdapter` no pacote `repository`.
  - O adapter usa `saveAndFlush` e traduz a violação da constraint única para `RecursoDuplicadoException`. Assim, dois cadastros simultâneos da mesma matrícula resultam em 409, e não em 500.
- **Erros sem efeito colateral na API existente:**
  - A nova `RecursoDuplicadoException` (`shared`) vira 409 no `ApiExceptionHandler`.
  - A validação do domínio (`IllegalArgumentException`) vira 400 **só nos dois controllers novos**. Um handler global mudaria o status de erro dos endpoints já existentes, inclusive os do RF02.
- **Fronteira verificada no build:** a nova **regra 11** do `ArquiteturaTest` proíbe `colaborador` e `catalogo` de depender de qualquer módulo além do `shared`. Isso inclui `competencia` (IA), `aluno` e um ao outro.
- **Schema:**
  - Tabelas novas `colaborador` e `curso_catalogo`, com `scripts/sql/colaborador_catalogo.sql` para prod.
  - As tabelas `aluno` e `curso` não mudaram.
- **Pipeline CI/CD (Jenkins):** o `Jenkinsfile` não foi alterado. A regra 11 entra no estágio 2a, que já executa o `ArquiteturaTest`, e os testes novos entram no estágio 2 (`mvn clean verify`).

**Relação com o ADR-005:** o RF02 continua classificando o `Aluno`, como o ADR-005 decidiu. A partir deste ADR, o "colaborador" do case passa a ser o `Colaborador`. Ligar a classificação ao `Colaborador` é uma evolução do RF02 e exigirá rever o contrato `colaboradorId` do `ml-service`. A regra 11 só proíbe o cadastro de conhecer a IA; o sentido contrário, `competencia → colaborador` pela porta, continua permitido.

**Consequências e riscos aceitos:**

- **Conceitos parecidos em paralelo:** `Aluno` × `Colaborador` e `curso` × `curso_catalogo`. A tabela `curso` da gamificação segue criando cursos implicitamente na conclusão, sem relação com o catálogo.
- **Schema em produção:** o script precisa ser aplicado antes do deploy. Foi escrito para o Hibernate 6, mas não foi validado em PostgreSQL real.
- **Dados pessoais (RNF03) sem controle de acesso:** os endpoints não têm autenticação, como o restante da API. O e-mail aparece na listagem.
- **Listagem sem paginação:** adequada ao volume atual.
- **Sem atualização nem remoção:** o RF01 pede cadastro e consulta.
- **Lacunas de verificação:** a validação foi local, com `mvn clean verify` e o smoke test contra a aplicação empacotada usando H2. A aplicação não foi executada contra PostgreSQL, a pipeline não foi executada no Jenkins e o frontend não foi buildado (a máquina de desenvolvimento não tem Node).

**Smoke test e frontend:**

- **Smoke test** (`scripts/integration_tests-endpoints.sh`, estágio 8): cadastra, lista e consulta por id colaborador e curso, e confere os erros do contrato (409 para repetido, 400 para e-mail inválido, 404 para inexistente). Matrícula e código levam um sufixo único por execução, porque o banco do HOMOL persiste entre deploys. Executado duas vezes seguidas contra a aplicação local, os 14 passos do RF01 passaram nas duas.
- **Frontend:** abas **Colaboradores** e **Catalogo de Cursos** (`ColaboradoresTab.vue`, `CatalogoTab.vue`), com cadastro, consulta por id e listagem. Assim como as outras abas, não têm regra de negócio: as mensagens de validação vêm da API.

## 6. Evidência da Resolução

### Resultados medidos

| Verificação | Resultado |
|---|---|
| Linha de base (`dev` antes do RF01, `mvn clean verify`) | 139 testes, 0 falhas; cobertura de instruções de **91,8%** |
| `mvn clean verify` com o RF01 | **235 testes, 0 falhas**; cobertura de instruções de **93,8%**. Todas as classes novas (domínio, service, adapter, controller, DTO e entity) com 100% de instruções e de branches |
| Testes do RF02 (`ClassificacaoControllerTest`, `ClassificacaoDeCompetenciaServiceTest`, `ClassificadorMlRestAdapterTest`) | Continuam passando (3 + 5 + 6) |
| PMD (`mvn pmd:pmd`) | 0 violações, igual à linha de base |
| **Mutação das regras do ArchUnit:** classes temporárias em `colaborador.service` importando `competencia.domain.NivelCompetencia` e `ColaboradorRepository`, e em `catalogo.domain` importando `aluno.domain.Aluno` | A regra 11 reprovou apontando as duas dependências entre módulos; a regra 4 reprovou apontando o repository no service. Os mutantes foram feitos numa cópia descartável |

| Peça | Papel |
|---|---|
| `ColaboradorTest`, `CursoCatalogoTest` | Domínio puro: normalização, obrigatoriedade, formato, tamanhos, igualdade |
| `ColaboradorServiceTest`, `CursoCatalogoServiceTest` | Casos de uso sem Spring e sem banco (fakes): cadastro, duplicidade (após normalização), dado inválido não persiste, listagem, 404 |
| `ColaboradorPortContract`, `CursoCatalogoPortContract` | **Mesma suíte** no fake (`*FakePortTest`) e no JPA real em H2 (`*JpaPortTest`), incluindo a constraint única virando `RecursoDuplicadoException` |
| `ColaboradorControllerTest`, `CursoCatalogoControllerTest` | Contrato HTTP com MockMvc standalone e service mockado (Mockito): 201 + `Location`, 200, 400, 404 e 409 |
| `ArquiteturaTest` (regras 4 e 11) | Fronteira do cadastro verificada no estágio 2a |

### C4 Component — RF01 na API Core

Diagrama de **Componentes (C4 Nível 3)** da API Core com os módulos do RF01. O módulo `colaborador` aparece detalhado, e `catalogo` segue o mesmo desenho. A IA (`competencia` e `ml-service`) fica fora da fronteira do cadastro. As setas pontilhadas indicam "implementa".

```mermaid
graph TD
    usuario["Colaborador / RH<br/>[Pessoa]<br/>Cadastra e consulta colaboradores e cursos"]
    spa["Frontend Vue 3<br/>[Container: SPA]"]
    db[("PostgreSQL 16<br/>[Container: Banco relacional]<br/>colaborador, curso_catalogo<br/>(demais tabelas omitidas)")]
    ml["ml-service<br/>[Container: Python / FastAPI]<br/>RF02 (ADR-005)"]
    arch["ArquiteturaTest<br/>[ArchUnit - Jenkins estágio 2a]<br/>Regra 11: cadastro só depende de si e do shared"]

    subgraph core ["API Core [Container: Java 17 / Spring Boot - Monólito Modular]"]
        subgraph m_colab ["Módulo colaborador (RF01)"]
            c_ctrl["ColaboradorController<br/>[Component: REST]<br/>/api/colaboradores<br/>201, 200, 400, 404, 409"]
            c_svc["ColaboradorService<br/>[Component: application service]<br/>Valida pelo domínio, checa duplicidade, salva"]
            c_port["ColaboradorPort<br/>[Component: porta]"]
            c_dom["Colaborador<br/>[Component: domínio]<br/>Matrícula única, e-mail válido"]
            c_adp["ColaboradorJpaAdapter<br/>[Component: adapter]<br/>saveAndFlush; constraint única → 409"]
        end

        subgraph m_cat ["Módulo catalogo (RF01)"]
            k_ctrl["CursoCatalogoController<br/>[Component: REST]<br/>/api/catalogo/cursos"]
            k_svc["CursoCatalogoService<br/>[Component: application service]"]
            k_port["CursoCatalogoPort<br/>[Component: porta]"]
            k_dom["CursoCatalogo<br/>[Component: domínio]<br/>Código único, carga horária > 0"]
            k_adp["CursoCatalogoJpaAdapter<br/>[Component: adapter]"]
        end

        shared["ApiExceptionHandler,<br/>RecursoNaoEncontradoException (404),<br/>RecursoDuplicadoException (409)<br/>[Component: shared]"]

        subgraph m_ia ["Componentes de IA e gamificação (fora da fronteira do cadastro)"]
            comp["Módulo competencia<br/>[Component]<br/>Classificação (RF02)"]
            gam["Módulos aluno, curso, assinatura,<br/>contribuicao, evento, notificacao"]
        end
    end

    usuario -->|"Usa [HTTPS]"| spa
    spa -->|"REST/JSON [síncrono]"| c_ctrl
    spa -->|"REST/JSON [síncrono]"| k_ctrl

    c_ctrl --> c_svc
    c_svc -->|"usa"| c_port
    c_svc -->|"valida"| c_dom
    c_adp -.->|"implementa"| c_port
    c_adp -->|"Lê/grava [JDBC]"| db

    k_ctrl --> k_svc
    k_svc -->|"usa"| k_port
    k_svc -->|"valida"| k_dom
    k_adp -.->|"implementa"| k_port
    k_adp -->|"Lê/grava [JDBC]"| db

    c_svc --> shared
    k_svc --> shared
    comp -->|"REST síncrono"| ml

    arch -.->|"Proíbe colaborador/catalogo → competencia, aluno<br/>e um ao outro; services sem JPA (regra 4)"| m_colab
    arch -.-> m_cat
```
