# Registro Arquitetural — B1 Architecture Lab

Registro cumulativo das decisões arquiteturais da plataforma de Gamificação para Educação Continuada.

**Equipe:** Luan Bruno Domingues de Oliveira (RA 210200) e Juan Pedro Jerônimo Guilen (RA 200679).

Cada decisão segue a mesma cadeia: RF → RNF → ASR + RPC → Alternativas → ADR → C4 → Evidência.

## Decisões

| ADR | Desafio | Decisão | C4 | Status |
|---|---|---|---|---|
| [ADR-001](ADR_desafio1.md) | 1 — Arquitetura macro | Monólito Modular com fronteiras verificadas no build e encerramento de mês idempotente | [Container](ADR_desafio1.md#6-evidência-da-resolução-arquitetura-c4-model) | Aceito |
| [ADR-002](ADR_desafio2.md) | 2 — Organização interna do Core | Ports & Adapters seletivo, sem reorganizar pacotes | [Component](ADR_desafio2.md#c4-component-do-core) | Aceito |
| [ADR-005](ADR_RF02.md) | AF — RF02 Classificação de competência | Serviço Python (FastAPI) dedicado, integrado por REST síncrono atrás de uma porta | [Container](ADR_RF02.md#6-evidência-da-resolução-arquitetura-c4-model) | Aceito |
| [ADR-006](ADR_RF01.md) | AF — RF01 Cadastro e consulta de colaboradores e cursos | Módulos `colaborador` e `catalogo` no monólito, isolados da IA e da gamificação por regra de build | [Component](ADR_RF01.md#c4-component--rf01-na-api-core) | Aceito |

## Matriz Cumulativa de ASRs

| ASR | Qualidade | Desafio | O que altera | Como é verificado |
|---|---|---|---|---|
| **ASR-1** | Manutenibilidade | 1 | Estrutura do Core: módulos sem ciclos, dados privados de cada módulo | Regras 1 a 3 do `ArquiteturaTest` |
| **ASR-2** | Modificabilidade | 2 | Estrutura: cada regra em um único lugar, o domínio | Experimento de troca do critério de apuração; regra 2 do `ArquiteturaTest` |
| **ASR-3** | Testabilidade | 2 | Estrutura e dependências: services dependem de portas | Mini-lab com fake e JPA; regras 4 a 6 do `ArquiteturaTest` |
| **ASR-7** | Modificabilidade do classificador | AF/RF02 | Implantação: ML em container próprio, acessado por porta e contrato JSON | Regra 10 do `ArquiteturaTest`; testes do adapter com HTTP simulado; pytest no estágio 2c |
| **ASR-8** | Isolamento do núcleo de cadastro (RNF04) | AF/RF01 | Estrutura: `colaborador` e `catalogo` só dependem de si e do `shared` | Regras 4 e 11 do `ArquiteturaTest` (com teste de mutação); suítes de contrato fake/JPA |

## Evidências

| Desafio | Evidência | Onde |
|---|---|---|
| 1 | Regras de arquitetura no build | `src/test/java/.../ArquiteturaTest.java`; estágio 2a do `Jenkinsfile` |
| 1 | Idempotência do encerramento | `src/test/java/.../EncerramentoDoMesIntegrationTest.java` |
| 2 | Mini-lab: casos de uso sem Spring e sem banco | `src/test/java/.../MesDeContribuicoesServiceTest.java`; `src/test/java/.../fake/` |
| 2 | Mini-lab: mesma suíte no fake e no JPA | `src/test/java/.../MesDeContribuicoesPortContract.java` |
| 2 | Resultados medidos | [ADR-002, seção 6](ADR_desafio2.md#resultados-medidos) |
| RF02 | Caso de uso, adapter REST e endpoint sem o container Python | `src/test/java/.../ClassificacaoDeCompetenciaServiceTest.java`, `ClassificadorMlRestAdapterTest.java`, `ClassificacaoControllerTest.java` |
| RF02 | Testes do serviço Python | `ml-service/tests/test_classificadores.py`, `ml-service/tests/test_api.py`; estágio 2c do `Jenkinsfile` |
| RF01 | Domínio, casos de uso e HTTP do cadastro | `ColaboradorTest`, `CursoCatalogoTest`, `*ServiceTest`, `*ControllerTest` (Mockito) |
| RF01 | Mesma suíte no fake e no JPA | `ColaboradorPortContract`, `CursoCatalogoPortContract` |
| RF01 | Resultados medidos | [ADR-006, seção 6](ADR_RF01.md#resultados-medidos) |

Para reproduzir: `mvn clean verify` e, no serviço Python, `docker build --target test ml-service` (ou `pytest` dentro de `ml-service/`). O relatório de cobertura fica em `target/site/jacoco/index.html`.
