# ESTUDO DE CASO 1 para a Prova AF – DEVOPS e QA – 01/12/2026

## Situação-problema

Uma empresa de educação corporativa pretende desenvolver uma plataforma

inteligente para apoiar a formação de profissionais. A solução deverá permitir que

colaboradores realizem avaliações de competências, recebam recomendações

personalizadas de cursos e acompanhem sua evolução.

A equipe de desenvolvimento propõe utilizar Spring Boot (Java) para as funcionalidades

de negócio, Python para Machine Learning (ML), RabbitMQ para mensageria e REST

para comunicação entre aplicações.

Além disso, a plataforma deverá incorporar um mecanismo de Retrieval-Augmented

Generation (RAG), capaz de consultar documentos institucionais, e agentes de IA,

responsáveis por coordenar tarefas de orientação e acompanhamento da

aprendizagem.

A organização possui uma equipe de desenvolvimento reduzida e deseja evitar

complexidade operacional desnecessária. Entretanto, prevê crescimento do número de

usuários e a necessidade de evolução independente de determinados componentes.

Durante o levantamento de requisitos, foram identificadas as seguintes necessidades:

ID

Requisito

RF01

Permitir o cadastro e a consulta de colaboradores e

cursos.

RF02

Classificar o nível de competência do colaborador

utilizando ML.

RF03

Recomendar cursos utilizando informações

recuperadas de documentos institucionais por RAG.

RF04

Permitir que agentes de IA coordenem atividades de

orientação e acompanhamento, com autorização do

usuário.

RF05

Permitir que o usuário acompanhe o andamento das

solicitações de treinamento de modelos.

RNF01

Responder a 95% das consultas de classificação em

até 2 segundos, sob carga de 300 usuários

simultâneos.

RNF02

Continuar aceitando solicitações de treinamento

quando o serviço de ML estiver temporariamente

indisponível.

RNF03

Proteger os dados pessoais e controlar o acesso dos

agentes às informações e ferramentas.

RNF04

Permitir a evolução independente dos componentes de

IA, sem comprometer as funcionalidades de cadastro e

consulta.

RNF05

Manter custos de infraestrutura e operação

compatíveis com uma equipe técnica reduzida.

A equipe precisa decidir entre duas alternativas:

Alternativa A — Monolito modular híbrida: manter as funcionalidades centrais em uma

aplicação modular, integrando serviços especializados de IA quando necessário.

Alternativa B — Microsserviços: decompor as funcionalidades em serviços

independentes, com comunicação por APIs e eventos.

## Comando da questão

Considerando o cenário apresentado, elabore uma proposta de arquitetura de software

e justifique suas decisões, respondendo aos itens:

**a) Organização arquitetural no código (6 pontos)**

Escolha entre a Alternativa A e a Alternativa B, ou proponha uma solução híbrida.

Justifique sua escolha considerando modularidade, acoplamento, escalabilidade,

manutenção e complexidade operacional.

**b) Representação da arquitetura com C4 (1 ponto)**

Elabore um diagrama C4 de nível 2 (Contêineres), identificando as principais

aplicações, serviços, bancos de dados e mecanismos de comunicação. O diagrama

deverá representar a integração das funcionalidades de negócio com ML, RAG e

agentes de IA, além de identificar os limites de implantação da solução.

**c) Comunicação arquitetural (2 pontos)**

Indique quais interações deverão utilizar REST e quais poderão utilizar RabbitMQ.

Justifique as escolhas considerando o tempo de processamento, a necessidade de

resposta imediata, o desacoplamento e o tratamento de falhas.

**d) Requisitos arquiteturalmente significativos — ASRs (0,5 ponto)**

Selecione três requisitos da tabela que considere arquiteturalmente significativos

(ASRs). Para cada um, explique como influencia uma decisão de organização,

integração, infraestrutura ou segurança da arquitetura proposta.

**e) Registro da decisão arquitetural — ADR (0,5 ponto)**

Elabore um ADR resumido para a principal decisão arquitetural tomada, contendo

contexto, decisão, justificativa e uma consequência ou trade-off.

Orientação: não existe uma única arquitetura correta. A avaliação considerará a

consistência entre os requisitos, os diagramas, as escolhas tecnológicas e as

justificativas apresentadas.
