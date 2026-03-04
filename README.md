# Case Técnico – Conciliação Financeira com IA

Módulo de conciliação automática de transações financeiras, implementado como microserviço Cloud Native. Este repositório foca na API de query e persistência, integrada a um ecossistema orientado a eventos.

**Nota**: Para a defesa detalhada da arquitetura, trade-offs, estratégia de DevSecOps, IA, FinOps e **Liderança Técnica**, consulte o documento PDF em anexo no repositório: `Arquitetura_e_Lideranca_Tecnica.pdf`.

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
