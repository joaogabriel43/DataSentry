# DataSentry

> Pipeline de qualidade e validação de dados em tempo real para PostgreSQL

[![Build Status](https://img.shields.io/github/actions/workflow/status/joaogabriel43/DataSentry/backend-ci.yml?branch=master)](https://github.com/joaogabriel43/DataSentry/actions)
[![Java 21](https://img.shields.io/badge/Java-21-blue.svg)](https://openjdk.org/projects/jdk/21/)
[![Spring Boot](https://img.shields.io/badge/Spring_Boot-3.2-6db33f.svg)](https://spring.io/projects/spring-boot)
[![Angular](https://img.shields.io/badge/Angular-17-dd1b16.svg)](https://angular.dev)
[![License](https://img.shields.io/badge/License-MIT-green.svg)](LICENSE)

## 📌 O problema que resolve & Como funciona
A validação de grandes volumes de dados no PostgreSQL frequentemente leva a scripts isolados, gargalos de performance e falta de visibilidade sobre o histórico de anomalias. O **DataSentry** é um motor declarativo operado via YAML que traduz regras de negócio (nulos, ranges, formatos e anomalias estatísticas) em processos robustos de processamento em lote. 

O sistema orquestra Jobs independentes para cada regra, inserindo infrações em alta velocidade via JDBC, armazenando-as em partições de banco de dados nativas para retenção infinita, e consolidando a visão em um Dashboard dinâmico construído em Angular.

### Arquitetura & Fluxo
```mermaid
graph TD
    subgraph "Rule Definition"
        A[datasentry-rules.yaml] -->|YamlRuleLoader| B(ValidationRule Domain)
    end

    subgraph "Spring Batch (Job Execution)"
        B -->|Schedules| C{Validation Job}
        C -->|1. beforeStep| D[Calculate Z-Score via SQL]
        C -->|2. Chunk 1000| E[JdbcPagingItemReader]
        E -->|ItemProcessor| F[Validate Math/Regex/Null]
        F -->|Violations| G[JdbcBatchItemWriter]
    end

    subgraph "Infrastructure"
        D -.-> H[(PostgreSQL)]
        E -.-> H
        G -.-> H
        C -->|afterJob| I[AlertingService]
        I -->|Fallback/Retry| J((NotifyFlow API))
    end

    subgraph "Presentation Layer"
        K[Angular 17 Dashboard] -->|Paginated Query| L[AdminController]
        L -->|JPA Pageable| H
    end
```

## 🚀 Stack e Justificativas
- **Java 21 & Spring Boot 3.2**: Foco em virtual threads (futuro) e maturidade do ecossistema.
- **Spring Batch 5**: Utilizado não como um processador linear simples, mas orquestrado dinamicamente. O `JdbcPagingItemReader` e `JdbcBatchItemWriter` garantem a leitura baseada em cursor e inserções de altíssimo throughput.
- **Clean Architecture & CQRS Prático**: O motor batch é totalmente desacoplado da visualização. Enquanto as gravações ignoram o Hibernate em favor do JDBC puro (prevenindo OOM e flush overhead), as consultas de histórico no Dashboard consomem uma interface `JpaRepository` simplificada, unindo o melhor dos mundos.
- **Testcontainers & jqwik**: Testes de integração usam instâncias reais do PostgreSQL para aferir o Job em datasets com +10k registros, validando a ausência de gargalos. Property-based tests testam bordas estatísticas difíceis.
- **PostgreSQL Range Partitioning**: O armazenamento das violações utiliza particionamento nativo de banco de dados por faixa temporal, garantindo performance de inserção massiva e arquivamento eficiente sem `DELETE`s destrutivos.

## 🧠 Desafios técnicos resolvidos

1. **Z-Score em Larga Escala via SQL in-memory chunking**
   - *Problema:* Avaliar uma coluna inteira por desvio padrão travava o banco ou o container na JVM clássica.
   - *Solução:* O `StepExecutionListener#beforeStep` envia um `SELECT AVG(), STDDEV()` e ejeta na `ExecutionContext`. O `ItemProcessor` lê esses valores constantes e processa os milhares de registros matematicamente em memória sem round-trips extras ao banco. Adicionamos bypass instantâneo se `stddev == 0`.

2. **Bulk Insert OOM (Out Of Memory)**
   - *Problema:* Gravar 100.000 violações via Spring Data JPA sobrecarregava o 1º Level Cache do Hibernate (Persistence Context), derrubando a memória da aplicação.
   - *Solução:* Descarte do Hibernate no fluxo Batch. Escrita utilizando estritamente o `JdbcBatchItemWriter` com statements puros, injetados a cada 1.000 (chunk size) records diretamente.

3. **Resilience4j no Alerta (Fallback Pattern)**
   - *Problema:* Uma indisponibilidade de milissegundos da API de notificação (NotifyFlow) abortava todo o Job de Batch.
   - *Solução:* Implementado o módulo `@Retry` do Resilience4j no Adapter da API. Em caso de 3 `RestClientException`, um Fallback method é acionado, apenas logando no stdout e confirmando a transação do batch.

   - *Solução:* A separação física de interfaces para operações críticas vs visualização. O frontend lê dados via entidade `@Entity ValidationViolation`, beneficiando-se das APIs de Paginação do Spring Data `Page<T>`, enquanto o Batch desconhece essa entidade, manipulando registros (`java.lang.Record`).

5. **Gerenciamento de Volume de Dados (Table Partitioning)**
   - *Problema:* Acúmulo de milhões de registros na tabela de violações ao longo do tempo, gerando lentidão nas consultas de histórico e impossibilidade de expurgar (pruning) dados velhos sem onerar o banco com queries de deleção em massa.
   - *Solução:* Adoção de **Range Partitioning** no PostgreSQL (arquitetado via Flyway Migration `V3`). A tabela base é particionada mensalmente (`detected_at`), usando uma função genérica e triggers (PL/pgSQL) para provisionar partições dinamicamente. O expurgo vira um simples `DROP TABLE`, ocorrendo em milissegundos (O(1)).

## 🎬 Demonstração
![DataSentry Demo](docs/demo.gif)

## 📦 Deploy & Execução Local

### Executar Localmente
Certifique-se de possuir o Docker Desktop e o Java 21 instalados.
```bash
# Clone the repository
git clone https://github.com/joaogabriel43/DataSentry.git
cd DataSentry

# Subir a aplicação Spring Boot (Rodará o Flyway automaticamente com o H2/Testcontainers se ajustado)
./mvnw spring-boot:run

# Subir o Frontend Angular
cd data-sentry-ui
npm install
ng serve
```
A API estará em `http://localhost:8080` e o Dashboard em `http://localhost:4200`.

### Deploy em Produção
O CI/CD processa imagens no formato multi-stage build, depositando no GitHub Container Registry (GHCR).
- **Backend**: Publicado no [Render](https://render.com).
- **Frontend**: Hospedado no [Vercel](https://vercel.com).

## 🌍 Trilogia de Dados
O **DataSentry** é a etapa de qualidade da Trilogia de Dados, complementando a governança corporativa:
- **ContractGuard**: Segurança e validação de contratos de APIs.
- **SchemaSync**: Gestor e analisador de risco de migrations SQL.
- **DataSentry** *(Este repositório)*: Engine de validação de anomalias in-database.
