# BitAgora — Plataforma Acadêmica Colaborativa (IFSP)

Projeto Final da disciplina **APIs e Microsserviços (APIM)** — IFSP Câmpus Guarulhos (Tema 5: Fórum de Discussões e Área de Estudo de Algoritmos).

**Equipe Técnica:**
- Albert Simão Soares (GU3053881)
- Arthur Vassoler Ribeiro (GU3053997)
- Dandara Santos de Almeida (GU3054888)
- Rayssa Soares Oliveira Azevedo (GU3053989)

---

## Arquitetura do Repositório

O sistema partiu de um **Monólito Modular** (registrado na tag `monolito-modular`) e teve o Bounded Context **Fórum** (*Core Domain*) extraído para um microsserviço independente na branch `projeto-final`:

```text
BitAgora/
├── forum-service/   # Microsserviço do Fórum (Spring Boot, porta 8081, H2 em arquivo + Flyway)
└── monolito/        # Monólito Modular restante (Spring Boot, porta 8080)
                     # Módulos: algoritmos, gamificacao, identidade, moderacao, notificacoes, suporte
                     # Integração: integracao/forum/ForumHttpClient (ACL usando RestClient)
```

### Como os dois projetos se comunicam
1. No `monolito`, os módulos **Seguimento e Notificações** e **Gamificação** dependem apenas da interface pública `ForumFacade` (respeitando as regras de fronteira entre contextos).
2. A implementação `ForumHttpClient` atua como **Camada Anticorrupção (ACL)** e utiliza `RestClient` para consultar o `forum-service` via HTTP/JSON nos endpoints `/api/v1/forum/topicos/{id}/resumo`, `/api/v1/forum/topicos/{id}/participantes` e `/api/v1/forum/usuarios/{id}/contribuicoes`.
3. O `forum-service` adota o padrão **Database per Service**, mantendo seu próprio banco H2 persistido em arquivo (`./data/forumdb`) gerenciado por migrações Flyway (`V1` estrutura + `V2` carga inicial).

---

## Pré-requisitos

- **Java 21** (ou superior) instalado e configurado no `PATH`.
- **Maven Wrapper** (`./mvnw` / `mvnw.cmd`) já incluído em ambos os diretórios (não é necessário instalar Maven globalmente).
- *(Opcional)* **Docker / Docker Compose** caso deseje subir o `forum-service` em container.
- **`curl`** para executar os testes de demonstração (no Windows PowerShell, utilize `curl.exe` para evitar o alias `Invoke-WebRequest`).

---

## Como subir os dois projetos

É necessário iniciar **primeiro o microsserviço `forum-service`** (porta `8081`) e **depois o `monolito`** (porta `8080`), em dois terminais separados.

### Terminal 1 — Subir o microsserviço `forum-service` (porta `8081`)

**Linux / macOS / Git Bash:**
```bash
cd forum-service
./mvnw spring-boot:run
```

**Windows (PowerShell / CMD):**
```powershell
cd forum-service
.\mvnw.cmd spring-boot:run
```

*(Alternativa com Docker Compose)*:
```bash
cd forum-service
docker compose up --build
```

Ao subir, o Flyway cria as tabelas e popula **2 tópicos iniciais** (IDs `1` e `2`) e **2 respostas iniciais** (IDs `1` e `2`).
- **Health check (Actuator):** `http://localhost:8081/actuator/health`
- **Contrato OpenAPI:** `http://localhost:8081/openapi.yaml`
- **Console H2:** `http://localhost:8081/h2-console` (JDBC URL: `jdbc:h2:file:./data/forumdb;AUTO_SERVER=TRUE`, usuário: `forum`, senha: `forum`)

---

### Terminal 2 — Subir o `monolito` (porta `8080`)

**Linux / macOS / Git Bash:**
```bash
cd monolito
./mvnw spring-boot:run
```

**Windows (PowerShell / CMD):**
```powershell
cd monolito
.\mvnw.cmd spring-boot:run
```

> Caso o `forum-service` esteja rodando em outro endereço ou porta, defina a variável de ambiente `FORUM_SERVICE_URL` antes de iniciar o monólito (o valor padrão é `http://localhost:8081`).

---

## Demonstração do fluxo completo com `curl`

A sequência abaixo demonstra o ciclo completo de uso no **microsserviço Fórum (`:8081`)** e o consumo dessas informações pelos módulos **Notificações** e **Gamificação** no **Monólito (`:8080`)** via ACL + `RestClient`.

> **Observação:** considerando o banco recém-criado pelo Flyway (com os tópicos `1` e `2` da carga inicial), o novo tópico criado no passo 2 receberá o **`id = 3`** e a nova resposta no passo 3 receberá **`id = 3`**. Caso já tenha executado testes anteriores, ajuste o `{id}` conforme o retorno do passo 2.

### 1. Verificar saúde do `forum-service` e listar tópicos iniciais
```bash
curl -s http://localhost:8081/actuator/health
curl -s http://localhost:8081/api/v1/forum/topicos
```

### 2. Criar um novo tópico no Fórum (`POST /api/v1/forum/topicos`)
```bash
curl -i -X POST http://localhost:8081/api/v1/forum/topicos \
  -H "Content-Type: application/json" \
  -d '{
    "titulo": "Como evitar TLE em grafos densos?",
    "conteudo": "Minha implementacao de Dijkstra esta estourando o tempo limite.",
    "autorId": 10,
    "categoria": "grafos"
  }'
```
*Esperado:* `201 Created` com `"id": 3`, `"status": "ABERTO"` e `"totalRespostas": 0`.

### 3. Enviar uma resposta ao tópico `3` (`POST /api/v1/forum/topicos/3/respostas`)
```bash
curl -i -X POST http://localhost:8081/api/v1/forum/topicos/3/respostas \
  -H "Content-Type: application/json" \
  -d '{
    "autorId": 20,
    "conteudo": "Use lista de adjacencia com PriorityQueue e evite reprocessar vertices ja visitados."
  }'
```
*Esperado:* `201 Created` com `"id": 3`, `"topicoId": 3`, `"autorId": 20`, `"aceita": false`.

### 4. Votar positivamente na resposta `3` (`POST /api/v1/forum/respostas/3/votos`)
```bash
curl -i -X POST http://localhost:8081/api/v1/forum/respostas/3/votos \
  -H "Content-Type: application/json" \
  -d '{
    "usuarioId": 10,
    "positivo": true
  }'
```
*Esperado:* `200 OK` com `"votos": 1`.

### 5. Autor do tópico (`autorId: 10`) aceita a resposta `3` (`PATCH .../aceitar`)
```bash
curl -i -X PATCH http://localhost:8081/api/v1/forum/topicos/3/respostas/3/aceitar \
  -H "Content-Type: application/json" \
  -d '{
    "autorId": 10
  }'
```
*Esperado:* `200 OK` com `"aceita": true`.

### 6. Fluxo consumidor 1 — Notificações no Monólito (`:8080`) chamando o Fórum (`:8081`)

Um usuário (`usuarioId: 30`) passa a seguir o tópico `3`, consulta seu feed e dispara uma notificação aos participantes do tópico. Internamente, o `SeguimentoService` chama a `ForumFacade`, que consulta o `forum-service` via `ForumHttpClient`:

```bash
# Seguir o tópico 3 (chama GET /api/v1/forum/topicos/3/resumo)
curl -i -X POST http://localhost:8080/api/notificacoes/usuarios/30/seguindo/3

# Consultar o feed do usuário 30 (atualizado em tempo real com dados do forum-service)
curl -i http://localhost:8080/api/notificacoes/usuarios/30/feed

# Notificar participantes do tópico 3 (chama /resumo e /participantes no forum-service)
curl -i -X POST "http://localhost:8080/api/notificacoes/topicos/3/notificar?mensagem=Solucao+aceita+no+topico"
```
*Esperado:* `201 Created` no seguimento, `200 OK` no feed exibindo o resumo do tópico `3`, e `200 OK` em `/notificar` retornando `"destinatarios": [10, 20]`.

### 7. Fluxo consumidor 2 — Gamificação no Monólito (`:8080`) chamando o Fórum (`:8081`)

O módulo de Gamificação consulta as contribuições do usuário `20` (que enviou 1 resposta aceita com 1 voto positivo) via `ForumHttpClient` (`GET /api/v1/forum/usuarios/20/contribuicoes`) e calcula sua pontuação:

```bash
curl -i http://localhost:8080/api/gamificacao/usuarios/20/pontos
```
*Esperado:* `200 OK` retornando `18` pontos (`2` da resposta + `15` da resposta aceita + `1` do voto) e nível `"BRONZE"`:
```json
{
  "usuarioId": 20,
  "pontos": 18,
  "nivel": "BRONZE",
  "contribuicoesForum": {
    "usuarioId": 20,
    "topicosCriados": 0,
    "respostasEnviadas": 1,
    "respostasAceitas": 1,
    "votosRecebidos": 1
  }
}
```

### 8. *(Opcional)* Testar fechamento de tópico, erro de validação e falha de comunicação

```bash
# Fechar o tópico 3 (somente o autorId 10 pode fechar)
curl -i -X PATCH http://localhost:8081/api/v1/forum/topicos/3/fechar \
  -H "Content-Type: application/json" \
  -d '{"autorId": 10}'

# Tentar criar tópico sem título (retorna 400 Bad Request com ErroResponse)
curl -i -X POST http://localhost:8081/api/v1/forum/topicos \
  -H "Content-Type: application/json" \
  -d '{"titulo": "", "conteudo": "Teste", "autorId": 10}'
```

> **Teste de resiliência (acoplamento síncrono):** ao encerrar o processo do `forum-service` (Ctrl+C no Terminal 1) e executar `curl -i http://localhost:8080/api/gamificacao/usuarios/20/pontos`, o monólito não consegue concluir a chamada REST síncrona e retorna erro `500` por indisponibilidade de conexão (`Connection refused`), evidenciando a necessidade de padrões como *timeout*, *retry* limitado e *circuit breaker* em produção.

---

## Executando os testes automatizados

```bash
# Testes do microsserviço Fórum
cd forum-service && ./mvnw test

# Testes do Monólito Modular (inclui testes de arquitetura ArchUnit e integração com ACL)
cd monolito && ./mvnw test
```
