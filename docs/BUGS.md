# Defeitos conhecidos — Restful-booker

**Ambiente:** Restful-booker público (https://restful-booker.herokuapp.com)
**Última atualização:** AAAA-MM-DD

## Legenda de status

| Status | Significado |
|---|---|
| **Confirmado** | Falhou no teste automatizado **e** foi reproduzido manualmente (Postman) |
| **Observado (Postman pendente)** | Falhou no teste automatizado; falta a reprodução manual |
| **A confirmar** | Relatado por terceiros; ainda não executado/confirmado neste ambiente |

> Só troque para **Confirmado** depois da reprodução manual, com data e evidência suas.

---

## 1. Defeitos (tag `bug-conhecido`)

| Id | Título | Severidade | Teste | Status |
|---|---|---|---|---|
| BUG-001 | `totalprice` decimal perde precisão | Alta | `ReservaRegraNegocioTest.totalDecimalPreservado` | A confirmar |
| BUG-002 | Data fora do formato AAAA-MM-DD é aceita | Alta | `ReservaRegraNegocioTest.dataInvalidaRejeitada` | A confirmar |
| BUG-003 | Checkout anterior ao checkin é aceito | Alta | `ReservaRegraNegocioTest.checkoutAntesDoCheckinRejeitado` | Observado (Postman pendente) |
| BUG-004 | Corpo sem campo obrigatório responde `500` em vez de `4xx` | Média | `ReservaNegativosTest.criarSemCampoObrigatorio` | Observado (Postman pendente) |

---

### BUG-001 — `totalprice` decimal perde precisão

- **Origem:** relato de terceiros (github.com/kat-kan/restful-booker-api-tests)
- **Passos:**
  1. `POST /booking` com `"totalprice": 100.10` (restante do corpo válido)
  2. `GET /booking/{id}` da reserva criada
- **Esperado [regra]:** `totalprice` igual a `100.10`
- **Obtido:** <preencher após executar>
- **Impacto:** valor financeiro gravado diferente do informado (cobrança errada, conciliação que não fecha)
- **Evidência:** <preencher>
- **Como confirmar:** `mvn test "-Dgroups=bug-conhecido" "-Dgrupos.excluidos=beeceptor"` + Postman

### BUG-002 — Data fora do formato AAAA-MM-DD é aceita

- **Origem:** relato de terceiros
- **Passos:**
  1. `POST /booking` com `"checkin": "10/01/2027"` e `"checkout": "15/01/2027"`
  2. `GET /booking/{id}` da reserva criada
- **Esperado [regra]:** `4xx`, reserva não criada
- **Obtido:** <preencher após executar>
- **Impacto:** data inválida gravada; período da reserva sem significado
- **Evidência:** <preencher>

### BUG-003 — Checkout anterior ao checkin é aceito

- **Observado em:** 2026-12-08, no teste automatizado
- **Passos:**
  1. `POST /booking` com `"checkin": "2027-01-10"` e `"checkout": "2027-01-05"` (restante do corpo válido)
- **Esperado [regra]:** `4xx`, reserva não criada
- **Obtido:** `200` (teste automatizado). Postman: <preencher `bookingid` e resposta>
- **Impacto:** reserva com período negativo gravada; cálculo de diárias e cobrança sem base válida
- **Evidência:** `AssertionError: Expected status code (>= 400 and < 500) but ... <200>` + <Postman>

### BUG-004 — Corpo sem campo obrigatório responde `500`

- **Observado em:** <data>, no teste automatizado
- **Passos:**
  1. `POST /booking` sem um campo obrigatório (<qual campo o teste remove>)
- **Esperado [regra]:** `4xx` (erro do cliente)
- **Obtido:** `500` (teste automatizado). Postman: <preencher>
- **Impacto:** o cliente não distingue erro próprio de falha do servidor; gera alarmes falsos de indisponibilidade
- **Evidência:** `Expected status code (>= 400 and < 500) but ... <500>` + <Postman>

---

## 2. Divergências de convenção (tag `regressao`, o teste afirma o observado)

Não são tratadas como `bug-conhecido`: são estáveis e não causam perda de dado. O teste afirma o comportamento observado para detectar mudança.

| Comportamento | Convenção esperada | Onde aparece |
|---|---|---|
| `DELETE /booking/{id}` responde `201` | `200` ou `204` | `ReservaCrudTest.fluxoCompleto` |
| `GET /ping` responde `201` com corpo `Created` | `200` | Health check (`publico.properties`) |
| `Accept` com lista de tipos (ex.: `application/json, application/javascript, ...`) responde `418` | Escolher um dos tipos aceitos | `ReservaNegativosTest.consultarComAcceptEmLista` |
| `GET /booking` (listagem) ignora o `Accept` | Mesmo tratamento das demais rotas | Observado na exploração |

> O `418` com `Accept` em lista pode ser argumentado como defeito (a lista é válida em HTTP e inclui `application/json`). Mantido aqui como divergência; a classificação é uma decisão sua.

---

## 3. Divergência de documentação

| Documentação | Observado |
|---|---|
| Página oficial: 10 registros, reset a cada 10 minutos | 3.323 ids na listagem |

---

## 4. Em investigação

| Item | Como verificar |
|---|---|
| `POST` que responde `418` grava a reserva mesmo assim? | `GET /booking?firstname=<nome>` após o `POST` |
| `totalNegativoRejeitado` (`totalprice` = `-1`) | Resultado ainda não registrado: rodar e aplicar a triagem |