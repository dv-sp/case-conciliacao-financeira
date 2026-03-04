# Case Técnico – Conciliação Financeira com IA

Módulo de conciliação automática de transações financeiras, implementado como microserviço Cloud Native. Este repositório foca na API de query e persistência, integrada a um ecossistema orientado a eventos.

** Nota:** Para a defesa detalhada da arquitetura, trade-offs, estratégia de DevSecOps, IA, FinOps e **Liderança Técnica**, consulte o documento PDF em anexo no repositório: `Arquitetura_e_Lideranca_Tecnica.pdf`.

---

##  Estrutura de Microserviços (Visão Geral)
- **MS-Load-Comprovantes:** Ingestão de arquivos.
- **MS-Ingestão-OpenBanking:** Consumo de APIs externas.
- **MS-Publisher-ERP:** Publicação de lançamentos.
- **API Motor VerteIA:** Motor de IA (Score de conciliação).
- **MS-Conciliacao-Query-API:** Este repositório (Persistência e REST).
- **MS-Fraude-Alerta:** Webhooks e notificações.

**Stack Principal:** Java 21, Spring Boot 3.2 (Virtual Threads), MongoDB, Redis, Kafka, JWT.

---

## Variáveis de Ambiente e Configuração

As configurações principais ficam no `application.yml` ou injetadas via ambiente:
- `MONGO_URI`: URI de conexão com o MongoDB (padrão: `mongodb://localhost:27017/conciliacao`)
- `REDIS_HOST`: Host do Redis para cache (padrão: `localhost`)
- `KAFKA_BOOTSTRAP`: Servidores do Kafka (padrão: `localhost:9092`)
- `JWT_ISSUER_URI`: URI do provedor OAuth2/Keycloak (padrão: `http://localhost:8080/realms/conciliacao`)

---

## Como Executar Localmente

**Pré-requisitos:** Java 21, Maven 3.9+, Docker e Docker Compose.

1. **Subir a Infraestrutura (MongoDB, Redis, Kafka, Kafka UI):**
```bash
docker-compose up -d

(A interface do Kafka UI estará disponível em http://localhost:9091)
 * Rodar a Aplicação:
<!-- end list -->
mvn spring-boot:run

🧪 Cobertura de Testes e Qualidade
O projeto utiliza JaCoCo para relatórios de cobertura (mínimo exigido na pipeline: 70%) e OWASP Dependency Check para scan de vulnerabilidades nas dependências.
Para executar os testes, validações e gerar relatórios:
mvn clean verify

 * Relatório de Cobertura: target/site/jacoco/index.html
 * Relatório OWASP: target/dependency-check-report.html
🔗 Endpoints Principais e Swagger
Com a aplicação rodando, a documentação interativa (OpenAPI 3) fica disponível em:
👉 http://localhost:8080/swagger-ui.html
Principais Rotas:
 * POST /api/v1/conciliacoes: Registra conciliação e aciona motor IA.
 * GET /api/v1/conciliacoes/{id}: Busca dados (com cache em Redis).
 * GET /api/v1/conciliacoes: Lista paginada com filtro por status.
 * GET /actuator/health: Health check (Liveness/Readiness).
<!-- end list -->
