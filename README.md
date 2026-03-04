# Case Técnico – Conciliação Financeira com IA

Módulo de conciliação automática de transações financeiras usando IA, implementado como
microserviço Cloud Native com Spring Boot 3.2, Java 21, MongoDB, Redis e Kafka.

---

## Arquitetura

O sistema é composto por microserviços que se comunicam via tópicos Kafka:

| Microserviço | Responsabilidade |
|---|---|
| MS-Load-Comprovantes | Ingere e normaliza comprovantes de arquivos |
| MS-Ingestão-OpenBanking | Consome dados transacionais Open Banking |
| MS-Publisher-ERP | Padroniza e publica lançamentos do ERP |
| **API Motor VerteIA** | **Motor de IA que calcula score de conciliação** |
| MS-Conciliacao-Query-API | Persiste resultados e expõe API REST (este repositório) |
| MS-Fraude-Alerta | Dispara alertas via webhook para o Teams |

### Por que estas tecnologias?

**Kafka:** Desacoplamento entre produtores e consumidores, suporte a replay de eventos,
alta throughput para volumetria de milhões de transações e durabilidade configurável.

**MongoDB:** Schema flexível para documentos de conciliação heterogêneos (comprovante vs.
OpenBanking vs. ERP têm estruturas diferentes). Índices compostos por `status + dataConciliacao`
garantem consultas eficientes mesmo com milhões de registros.

**Redis (TTL ~24h):** Camada de cache para leituras frequentes dos dados conciliados pelo ERP.
Reduz diretamente o custo de I/O no MongoDB e latência da API REST.

**Spring Boot 3.2 + Java 21:** Virtual Threads (Project Loom) aumentam throughput de I/O
sem adicionar complexidade de programação reativa. Ecossistema maduro com integração
nativa para Kafka, MongoDB, Redis e Spring Security OAuth2.

**OAuth2/JWT + API Gateway:** Autenticação stateless, compatível com múltiplos clients
(ERP, sistemas downstream). Cofre de Senhas (ex: HashiCorp Vault) centraliza rotação de
credenciais sem downtime.

---

## Segurança

- **Em trânsito:** TLS 1.3 obrigatório entre todos os serviços; JWT validado via Spring Security
- **Em repouso:** Criptografia em nível de storage no MongoDB Atlas / cloud provider
- **API:** `@PreAuthorize` por scope JWT, validação `@Valid` em todas as entradas, GlobalExceptionHandler
  que nunca vaza stack trace para o cliente
- **Pipeline:** OWASP Dependency Check (bloqueia build com CVE >= 7.0) + Trivy (scan da imagem Docker)
- **Secrets:** Nunca em código ou `application.yml`. Injetados via variáveis de ambiente / Vault

---

## FinOps

| Estratégia | Impacto |
|---|---|
| Cache Redis com TTL 24h | Reduz leituras MongoDB em ~70% para consultas do ERP |
| Autoscaling de consumers Kafka por lag | Escala só quando há fila, evita over-provisioning |
| Spot instances para workers de conciliação | Redução de até 70% no custo de compute |
| Índices compostos MongoDB (status+data) | Elimina full collection scans, reduz IOPS cobrado |
| Tagging de recursos por squad/domínio | Visibilidade de custo por área para chargeback |

---

## Observabilidade

- **Métricas:** Spring Actuator + Micrometer → Prometheus → Grafana
- **Health checks:** `/actuator/health` exposto para liveness/readiness no Kubernetes
- **Logs estruturados:** Pattern com `traceId` para correlação entre microserviços
- **Rastreamento distribuído:** Compatível com OpenTelemetry / Zipkin

---

## Como rodar

**Pré-requisitos:** Java 21, Maven 3.9+, Docker

```bash
# Subir toda a infraestrutura (MongoDB, Redis, Kafka, Kafka UI)
docker-compose up -d

# Rodar testes com relatório de cobertura
mvn clean verify

# Subir a aplicação
mvn spring-boot:run
