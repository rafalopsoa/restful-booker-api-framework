# Restful-booker API Framework

![Testes de API](https://github.com/rafalopsoa/restful-booker-api-framework/actions/workflows/testes-api.yml/badge.svg)

Framework de testes de API em Java, construído como **projeto de estudo e portfólio**, para a API pública de
reservas [Restful-booker](https://restful-booker.herokuapp.com/apidoc/index.html), criada para treino de testes
e que contém defeitos propositais.

**Destaques**

- Arquitetura em camadas: `config`, `specs`, `clients`, `models`, `factories`, `support`, `tests`.
- Cada teste cria a própria massa de dados e apaga o que criou (`@AfterEach`).
- Contrato validado com JSON Schema.
- Zero-row assertion aplicada aos filtros de reservas.
- Defeitos documentados em [`docs/BUGS.md`](docs/BUGS.md), com testes marcados como `bug-conhecido`.
- Triagem "ambiente × defeito": a suíte aborta com mensagem clara quando o ambiente está fora
  (comprovado com falhas simuladas no Beeceptor).
- Pipeline no GitHub Actions que verifica a instância pública antes da suíte e publica o relatório Allure como artefato.
- A senha nunca fica no código, não vai para o relatório e é bloqueada quando o ambiente é um mock público.

## Stack

Java 21 · Maven · JUnit 5.14 · Rest Assured 6.3.0 · Jackson · JSON Schema Validator · Allure (Java 2.35.6, CLI 3) · GitHub Actions

## Como rodar

Pré-requisitos: JDK 21, Maven 3.9+, Node.js (só para o relatório Allure).
O sistema sob teste é a instância pública https://restful-booker.herokuapp.com.

**1. Senha da API** (pública, de demonstração, publicada na documentação do Restful-booker) em variável de ambiente:

| Terminal | Comando |
|---|---|
| CMD (Windows) | `set RB_SENHA=password123` |
| PowerShell | `$env:RB_SENHA = "password123"` |
| bash (Linux/macOS) | `export RB_SENHA=password123` |

**2. Suíte padrão** (smoke + regressão + contrato), na pasta do projeto:

~~~
mvn clean test
~~~

**3. Relatório Allure** (CLI do Allure 3, via npm):

~~~
npm install -g allure
allure generate
allure open allure-report
~~~

### Perfis de execução

| Objetivo | Comando |
|---|---|
| Suíte padrão (a mesma da CI) | `mvn test` |
| Só smoke | `mvn test "-Dgroups=smoke"` |
| Conferir defeitos conhecidos | `mvn test "-Dgroups=bug-conhecido" "-Dgrupos.excluidos=beeceptor"` |
| Testar a triagem com falhas simuladas (Beeceptor) | `mvn test -Denv=beeceptor "-Dgroups=beeceptor" "-Dgrupos.excluidos=bug-conhecido"` |

Os perfis `bug-conhecido` e `beeceptor` ficam fora da suíte padrão (`grupos.excluidos` no `pom.xml`).
O perfil `beeceptor` exige um endpoint próprio no Beeceptor (`src/test/resources/ambientes/beeceptor.properties`).

## Estrutura

~~~
src/test/java/br/com/qa/restfulbooker/
├── config/     leitura do ambiente (-Denv) e da senha (variável de ambiente)
├── specs/      o que toda requisição tem em comum (base URI, JSON, timeouts, log, Allure)
├── clients/    um método por operação da API; devolvem a resposta, não verificam
├── models/     records que espelham o JSON (dinheiro em BigDecimal)
├── factories/  massa de dados válida e única
├── support/    TesteBase (verificação de ambiente, token, limpeza), tags, verificador de ambiente
└── tests/      apenas cenários e asserções
src/test/resources/
├── ambientes/  publico.properties e beeceptor.properties
├── schemas/    contratos JSON Schema
└── allure.properties
docs/           BUGS.md, cenários Gherkin e diário de comportamento
.github/workflows/testes-api.yml
~~~

## Decisões técnicas

| Decisão | Contexto | Alternativa descartada | Custo |
|---|---|---|---|
| Instância pública em vez de Docker local | O repositório do Restful-booker é antigo e não foi avaliado quanto a segurança | Rodar o repositório em Docker: exigiria executar código não avaliado na minha máquina e na CI | A suíte depende de um serviço externo e compartilhado |
| Clients devolvem `Response`, sem verificar status | O mesmo método serve para o caminho feliz e para os testes negativos | Client verificar o status: impediria testar `403`, `404`, `418` | Cada teste precisa escrever as próprias asserções |
| Dinheiro em `BigDecimal`, comparado com `compareTo` | `totalprice` é valor financeiro; `150.50` e `150.5` são o mesmo valor | `double` (nasce aproximado) ou `equals` (diferencia a escala) | Exige configurar o Rest Assured para devolver `BigDecimal` |
| Tag `bug-conhecido` em vez de `@Disabled` ou de ajustar o teste | O teste deve afirmar a regra e passar quando o defeito for corrigido | Ajustar o teste ao defeito: a suíte passaria a defender o defeito | Os testes de defeito precisam de um perfil próprio para rodar |
| `assumeTrue` no health check + verificação no pipeline | Ambiente fora do ar não é defeito; abortado não pode virar "verde" | Deixar os testes falharem por conexão: dezenas de falhas falsas | Na máquina local, tudo abortado termina com `BUILD SUCCESS`: é preciso olhar os *skipped* |
| Testes do Beeceptor fora da CI | Plano gratuito: 50 requisições/dia e endpoint público | Rodar a triagem a cada push: esgotaria o limite e criaria uma segunda dependência externa | Regressões no verificador só aparecem no perfil `beeceptor` (mitigado pelo teste de porta fechada, que roda na CI) |
| Senha só por variável de ambiente, sem evidência e bloqueada no mock | O relatório vira artefato da CI e o mock é público | Senha no `.properties` ou anexada ao relatório | O `/auth` não aparece com anexos no relatório |
| `Accept: application/json` exato | A API só aceita valores exatos no `Accept`; uma lista resulta em `418` | `ContentType.JSON` do Rest Assured, que envia uma lista de tipos | Um teste negativo (`consultarComAcceptEmLista`) documenta esse comportamento |

## Defeitos encontrados

Detalhes, passos, impacto e evidências em [`docs/BUGS.md`](docs/BUGS.md).

| Id | Título | Severidade | Status |
|---|---|---|---|
| BUG-001 | `totalprice` decimal perde precisão | Alta | <status> |
| BUG-002 | Data fora do formato AAAA-MM-DD é aceita | Alta | <status> |
| BUG-003 | Checkout anterior ao checkin é aceito | Alta | <status> |
| BUG-004 | Corpo sem campo obrigatório responde `500` em vez de `4xx` | Média | <status> |
| BUG-005 | Checkout igual ao checkin (zero diárias) é aceito | Média | <status> |
| BUG-006 | `totalprice` negativo é aceito | Alta | <status> |

Divergências de convenção HTTP (não tratadas como defeito, o teste afirma o comportamento observado):
`DELETE` e `/ping` respondem `201`; `Accept` com lista de tipos responde `418`.

## Rastreabilidade

Cenários em [`docs/cenarios.feature`](docs/cenarios.feature) · comportamento observado em
[`docs/diario-de-comportamento.md`](docs/diario-de-comportamento.md).

| Cenário (cenarios.feature) | Teste automatizado | Cobertura |
|---|---|---|
| Health check responde | `SaudeTest.pingResponde` | Total |
| Credencial válida gera token | `AutenticacaoTest.credencialValidaGeraToken` | Total |
| Listar ids de reservas | `ReservaContratoTest.contratoListaDeIds` | Total |
| Consultar uma reserva existente com o Accept padrão | — | Não automatizado |
| Criar reserva válida | `ReservaCrudTest.criarReserva`, `ReservaContratoTest.contratoReservaCriada` | Total |
| Alterar a reserva inteira com autenticação Basic | `ReservaCrudTest.fluxoCompleto` (passo PUT) | Parcial: o teste usa token, não Basic |
| Alterar parcialmente uma reserva com token válido | `ReservaCrudTest.fluxoCompleto` (passo PATCH) | Total |
| Excluir reserva existente | `ReservaCrudTest.fluxoCompleto` (passo DELETE) | Total |
| Excluir reserva com token vazio | `ReservaNegativosTest.excluirComTokenInvalido` | Parcial: token inválido, não vazio |
| Excluir reserva inexistente | — | Não automatizado |

Regras de negócio e defeitos (Módulo 10) são rastreados pelo `docs/BUGS.md`, que aponta o teste de cada defeito.

## Evidência da triagem de ambiente

Suíte smoke executada contra o mock com falha simulada (`503` no health check): todos os testes abortados,
nenhuma falha, nenhuma requisição ao `/auth`.

~~~
[INFO] Tests run: 4, Failures: 0, Errors: 0, Skipped: 4
[INFO] BUILD SUCCESS
~~~

Motivo registrado pelo JUnit em cada teste abortado:

~~~
AMBIENTE INDISPONÍVEL [beeceptor]: https://rafa-triagem.free.beeceptor.com/falhas/503 respondeu 503 (esperado 201) | Testes abortados: isto não é defeito da aplicação.
~~~

## Versão do sistema sob teste

Instância pública https://restful-booker.herokuapp.com, explorada a partir de 24/11/2026.
A página oficial informa 10 registros iniciais e reset a cada 10 minutos; em 24/11/2026 a listagem
devolveu 3.323 ids (divergência registrada no diário).
