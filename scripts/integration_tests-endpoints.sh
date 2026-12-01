#!/bin/bash
# Smoke test dos endpoints REST da aplicacao gamification.
# Uso: scripts/integration_tests-endpoints.sh [BASE_URL]   (padrao: http://localhost:8080)
# Sai com codigo != 0 se qualquer endpoint responder fora de 2xx.

BASE_URL="${1:-${BASE_URL:-http://localhost:8080}}"
FAILED=0

# req <descricao> <metodo> <caminho> [corpo-json]
req() {
  local desc="$1" method="$2" path="$3" body="${4:-}"
  local args=(-s -o /tmp/smoke_body.$$ -w "%{http_code}" -X "$method" "$BASE_URL$path")
  [ -n "$body" ] && args+=(-H "Content-Type: application/json" -d "$body")

  local code
  code=$(curl "${args[@]}")
  echo "== $desc: $method $path -> HTTP $code"
  cat /tmp/smoke_body.$$ 2>/dev/null; echo

  if [[ ! "$code" =~ ^2 ]]; then
    echo "FALHA: esperado 2xx, recebido $code"
    FAILED=1
  fi
}
trap 'rm -f /tmp/smoke_body.$$' EXIT

# req_status <descricao> <status-esperado> <metodo> <caminho> [corpo-json]
# Para os casos de erro do contrato (ex.: 409 de cadastro repetido).
req_status() {
  local desc="$1" esperado="$2" method="$3" path="$4" body="${5:-}"
  local args=(-s -o /tmp/smoke_body.$$ -w "%{http_code}" -X "$method" "$BASE_URL$path")
  [ -n "$body" ] && args+=(-H "Content-Type: application/json" -d "$body")

  local code
  code=$(curl "${args[@]}")
  echo "== $desc: $method $path -> HTTP $code (esperado $esperado)"
  cat /tmp/smoke_body.$$ 2>/dev/null; echo

  if [ "$code" != "$esperado" ]; then
    echo "FALHA: esperado $esperado, recebido $code"
    FAILED=1
  fi
}

# Extrai o "id" numerico do ultimo corpo de resposta (sem depender de jq no agente Jenkins).
ultimo_id() {
  sed -n 's/.*"id":\([0-9][0-9]*\).*/\1/p' /tmp/smoke_body.$$ 2>/dev/null | head -n 1
}

req "Lista alunos"               GET  /api/alunos
req "Cria assinatura (e aluno)"  POST /api/assinaturas/Luan
req "Consulta aluno"             GET  /api/alunos/Luan
req "Consulta assinatura"        GET  /api/assinaturas/Luan
req "Registra pagamento"         POST /api/assinaturas/Luan/pagamento
req "Registra contribuicao"      POST /api/meses/set-2026/contribuicoes '{"alunoNome":"Luan","peso":1.0}'
req "Consulta ranking"           GET  /api/meses/set-2026/ranking
req "Conclui curso (media 8.5)"  POST /api/alunos/Luan/cursos '{"cursoNome":"DevOps","media":8.5}'
req "Classifica competencia (ML)" POST /api/alunos/Luan/classificacao

# RF01 (ADR-006): cadastro e consulta de colaboradores e do catalogo de cursos.
# O banco do HOMOL persiste entre deploys (down sem -v): matricula e codigo sao unicos por
# execucao, senao o segundo build receberia 409 no cadastro.
SUFIXO="$(date +%s)$$"
MATRICULA="SMOKE-$SUFIXO"
CODIGO="SMOKE-$SUFIXO"

req "Cadastra colaborador (RF01)" POST /api/colaboradores \
  "{\"matricula\":\"$MATRICULA\",\"nome\":\"Smoke Test\",\"email\":\"smoke@empresa.com\",\"cargo\":\"QA\"}"
COLABORADOR_ID=$(ultimo_id)
req "Lista colaboradores"         GET  /api/colaboradores
if [ -n "$COLABORADOR_ID" ]; then
  req "Consulta colaborador por id" GET /api/colaboradores/$COLABORADOR_ID
else
  echo "FALHA: id do colaborador ausente na resposta do cadastro"
  FAILED=1
fi
req_status "Colaborador com matricula repetida" 409 POST /api/colaboradores \
  "{\"matricula\":\"$MATRICULA\",\"nome\":\"Outro\",\"email\":\"outro@empresa.com\"}"
req_status "Colaborador com email invalido"     400 POST /api/colaboradores \
  "{\"matricula\":\"X-$SUFIXO\",\"nome\":\"Outro\",\"email\":\"invalido\"}"

req "Cadastra curso no catalogo (RF01)" POST /api/catalogo/cursos \
  "{\"codigo\":\"$CODIGO\",\"titulo\":\"Smoke Test\",\"descricao\":\"Curso do smoke test\",\"cargaHoraria\":1}"
CURSO_ID=$(ultimo_id)
req "Lista catalogo de cursos"    GET  /api/catalogo/cursos
if [ -n "$CURSO_ID" ]; then
  req "Consulta curso por id"     GET  /api/catalogo/cursos/$CURSO_ID
else
  echo "FALHA: id do curso ausente na resposta do cadastro"
  FAILED=1
fi
req_status "Curso com codigo repetido"          409 POST /api/catalogo/cursos \
  "{\"codigo\":\"$CODIGO\",\"titulo\":\"Outro\",\"cargaHoraria\":1}"
req_status "Curso inexistente"                  404 GET  /api/catalogo/cursos/999999999

req "Actuator health"            GET  /actuator/health
req "Actuator prometheus"        GET  /actuator/prometheus

# Observabilidade da outbox (ASR-6): o backlog de eventos precisa estar exposto ao Prometheus.
# Depois do "Conclui curso" acima há um evento; o gauge existe mesmo com a fila vazia.
METRICS=$(curl -s "$BASE_URL/actuator/prometheus")
for metrica in outbox_eventos_pendentes outbox_eventos_falhos; do
  if echo "$METRICS" | grep -q "^$metrica"; then
    echo "== Metrica $metrica exposta"
  else
    echo "FALHA: metrica $metrica ausente em /actuator/prometheus"
    FAILED=1
  fi
done

if [ "$FAILED" -ne 0 ]; then
  echo "Smoke test FALHOU."
  exit 1
fi
echo "Smoke test OK."
