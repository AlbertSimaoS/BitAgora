# Extração do Bounded Context **Fórum**

## 1. Contextos definidos (Event Storming)

| Bounded Context | Tipo | Pacote no monólito | Situação |
|---|---|---|---|
| Autenticação | Generic | `identidade` | Dummy |
| Suporte | Generic | `suporte` | Dummy |
| **Fórum** | **Core** | `forum` | **Implementado (será extraído)** |
| Moderação | Generic | `moderacao` | Dummy (*pacote criado agora: estava faltando*) |
| Área de Estudos de Algoritmos | Core | `algoritmos` | Dummy |
| Seguimento e Notificação | Supporting | `notificacoes` | Fluxo real que chama o Fórum + dummy |
| Gamificação | Supporting | `gamificacao` | Fluxo real que chama o Fórum + dummy |

## 2. Como o Fórum é chamado pelos outros módulos

O Fórum expõe **uma única porta pública**: a interface `forum.api.ForumFacade` com DTOs próprios
(`TopicoResumoDto`, `ContribuicoesUsuarioDto`). Os outros módulos nunca acessam entity, repository nem service do Fórum.

**Seguimento e Notificação → Fórum** (`SeguimentoService`)
- `POST /api/notificacoes/usuarios/{u}/seguindo/{topicoId}` → chama `buscarResumoTopico(topicoId)` para **validar que o tópico existe** (404 se não existir) antes de registrar o seguimento.
- `GET /api/notificacoes/usuarios/{u}/feed` → para cada tópico seguido chama `buscarResumoTopico` e devolve título, status e **total de respostas atualizados**.
- `POST /api/notificacoes/topicos/{id}/notificar` → chama `listarParticipantesDoTopico(id)` (autor + quem respondeu) para saber **quem deve receber a notificação**.

**Gamificação → Fórum** (`GamificacaoService`)
- `GET /api/gamificacao/usuarios/{u}/pontos` → chama `buscarContribuicoesDoUsuario(u)` (tópicos criados, respostas, respostas aceitas, votos recebidos) e aplica a regra de pontuação: tópico = 5, resposta = 2, resposta aceita = 15, voto = 1.

Hoje a chamada é **síncrona e em memória** (injeção do bean `ForumFacade`). Depois da extração, a mesma interface passa a ser implementada por um **cliente HTTP** (`ForumHttpClient`), então os consumidores continuam funcionando sem mudança. Uma evolução natural é o Fórum publicar eventos (`RespostaCriada`, `RespostaAceita`, `RespostaVotada`) que Notificação e Gamificação consomem.

```mermaid
flowchart LR
  N["Seguimento/Notificação"] -->|"buscarResumoTopico / listarParticipantes"| F["ForumFacade (forum.api)"]
  G["Gamificação"] -->|"buscarContribuicoesDoUsuario"| F
  F --> S["ForumServiceImpl"] --> R["Repositories JPA"] --> H[("H2")]
```

## 3. Modelo escolhido: Arquitetura em Camadas

A arquitetura em camadas (Controller → Service → Repository → Entity, com DTOs) separa bem apresentação, regra de negócio e persistência. É simples de entender pela equipe e é o padrão nativo do Spring Boot. Como o Fórum é um CRUD rico (tópicos, respostas, votos, aceite) sem regras de domínio muito complexas, essa separação basta. Ela também isola o módulo atrás de uma fachada pública, o que facilita levar as camadas inteiras para o microsserviço.

## 4. Análise do repositório original

| Item | Estado encontrado | Ação |
|---|---|---|
| Estrutura por BC (`api` / `internal`) | Correta | Mantida |
| Fórum | Só um `/status`, `ForumServiceImpl` com TODO, pacotes vazios | **Implementado completo** (Entity, Repository, Service, DTOs, Controller, tratamento de erros) |
| `ForumFacade` | Só `buscarResumoTopico` | Ampliada com `listarParticipantesDoTopico` e `buscarContribuicoesDoUsuario` |
| Moderação | **Não existia** | Pacote `moderacao` criado com controller dummy |
| Notificação / Gamificação | Só `/status` | Fluxo real chamando a `ForumFacade` |
| Identidade, Suporte, Algoritmos | `/status` dummy | Mantidos (atendem ao requisito) |

## 5. Endpoints do monólito

| Módulo | Método | Endpoint | Status |
|---|---|---|---|
| Fórum | POST | `/api/forum/topicos` | Implementado |
| Fórum | GET | `/api/forum/topicos?categoria=` | Implementado |
| Fórum | GET | `/api/forum/topicos/{id}` | Implementado |
| Fórum | PUT | `/api/forum/topicos/{id}` | Implementado |
| Fórum | DELETE | `/api/forum/topicos/{id}?autorId=` | Implementado |
| Fórum | PATCH | `/api/forum/topicos/{id}/fechar` | Implementado |
| Fórum | POST | `/api/forum/topicos/{id}/respostas` | Implementado |
| Fórum | GET | `/api/forum/topicos/{id}/respostas` | Implementado |
| Fórum | PATCH | `/api/forum/topicos/{id}/respostas/{respostaId}/aceitar` | Implementado |
| Fórum | POST | `/api/forum/respostas/{respostaId}/votos` | Implementado |
| Notificação | POST | `/api/notificacoes/usuarios/{u}/seguindo/{topicoId}` | Implementado (chama Fórum; seguimentos em memória) |
| Notificação | DELETE | `/api/notificacoes/usuarios/{u}/seguindo/{topicoId}` | Implementado (em memória) |
| Notificação | GET | `/api/notificacoes/usuarios/{u}/feed` | Implementado (chama Fórum) |
| Notificação | POST | `/api/notificacoes/topicos/{id}/notificar` | Implementado (chama Fórum) |
| Notificação | GET | `/api/notificacoes/usuarios/{u}/alertas` | Dummy |
| Gamificação | GET | `/api/gamificacao/usuarios/{u}/pontos` | Implementado (chama Fórum) |
| Gamificação | GET | `/api/gamificacao/ranking` | Dummy |
| Gamificação | GET | `/api/gamificacao/usuarios/{u}/insignias` | Dummy |
| Moderação | POST | `/api/moderacao/denuncias` | Dummy |
| Moderação | GET | `/api/moderacao/denuncias` | Dummy |
| Autenticação | GET | `/api/identidade/status` | Dummy |
| Suporte | GET | `/api/suporte/status` | Dummy |
| Algoritmos | GET | `/api/algoritmos/status` | Dummy |

Regras de negócio do Fórum: só o autor edita, fecha, exclui ou aceita resposta (403). Tópico fechado não aceita edição nem resposta (422). Só existe uma resposta aceita por tópico. Ninguém vota na própria resposta (422). Recurso inexistente devolve 404 e validação inválida devolve 400.

## 6. Checklist de extração do Fórum para microsserviço

**Preparação (no monólito)**
- [x] Fórum isolado em `forum.api` (público) e `forum.internal` (privado)
- [x] Consumidores (Notificação, Gamificação) usam só a `ForumFacade` e os DTOs públicos
- [x] Entidades sem relacionamento JPA com tabelas de outros módulos (referências só por ID: `autorId`, `topicoId`)
- [x] Tabelas próprias com prefixo `forum_`
- [x] Teste de integração do fluxo (`FluxoForumIntegracaoTest`)
- [x] Teste de arquitetura (ArchUnit, `ArquiteturaTest`) proibindo importar `forum.internal` fora do Fórum

**Criação do microsserviço `forum-service`**
- [x] Novo projeto Spring Boot com banco próprio (database per service) → `forum-service/`, porta 8081, H2 `forumdb`
- [x] Mover `forum.internal` (controller, service, repository, domain, dto, exception) sem alterar a lógica (cópia idêntica; a remoção do monólito fica para a etapa Strangler)
- [ ] Publicar o contrato REST (OpenAPI) e versionar (`/api/v1/forum/...`)
- [ ] Endpoints internos para os métodos da fachada: `GET /topicos/{id}/resumo`, `GET /topicos/{id}/participantes`, `GET /usuarios/{id}/contribuicoes`
- [ ] Migrar os dados de `forum_topico` e `forum_resposta` (Flyway)
- [ ] Health check (Actuator) e configuração externa
- [ ] Dockerfile e docker-compose

**Adaptação do monólito (Strangler Fig)**
- [ ] Criar `ForumHttpClient implements ForumFacade` (RestClient/OpenFeign) com ACL traduzindo o JSON para os DTOs públicos
- [ ] Alternar entre implementação local e remota por profile/feature flag
- [ ] Timeout, retry e circuit breaker (Resilience4j) com fallback (ex.: feed devolve vazio, pontos ficam em cache)
- [ ] API Gateway roteando `/api/forum/**` para o `forum-service`
- [ ] Remover `forum.internal` e as tabelas do monólito depois de validar

**Comunicação e dados**
- [ ] Publicar eventos `TopicoCriado`, `RespostaCriada`, `RespostaAceita`, `RespostaVotada` (RabbitMQ/Kafka) para Notificação e Gamificação
- [ ] Validação de `autorId` via token JWT da Autenticação (sem acesso direto ao banco de usuários)
- [ ] Idempotência no consumo dos eventos

**Validação**
- [ ] Testes de contrato (Spring Cloud Contract/Pact) entre o `forum-service` e os consumidores
- [ ] Repetir o teste de fluxo Notificação/Gamificação → Fórum pela rede
- [ ] Observabilidade: logs com correlation-id e tracing distribuído
