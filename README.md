# java-concurrency-labs

Laboratório de exercícios práticos de concorrência em Java 21. Cada desafio é um módulo Maven independente que mostra um problema real de concorrência, como I/O paralelo, race condition, deadlock e produtor/consumidor, e implementa a solução.

Cada módulo tem dois documentos:

- `README.md`: enunciado do desafio, requisitos, critérios de aceite e como executar.
- `COMO-FUNCIONA.md`: explicação da solução e dos conceitos aplicados.

## Desafios

- [x] **Health Checker de URLs: sequencial x multithread** ([enunciado](healthCheckerStatusUrls/README.md) · [como funciona](healthCheckerStatusUrls/COMO-FUNCIONA.md))
- [x] **Transferências bancárias concorrentes** ([enunciado](bankTransferConcurrencyControl/README.md) · [como funciona](bankTransferConcurrencyControl/COMO-FUNCIONA.md))
- [x] **Processador de CSV com produtor e consumidores** ([enunciado](processorCSVProducerConsumer/README.md) · [como funciona](processorCSVProducerConsumer/COMO-FUNCIONA.md))
- [x] **Agregador de preços de passagens aéreas (Scatter-Gather)** ([enunciado](priceAggregatorScatterGather/README.md) · [como funciona](priceAggregatorScatterGather/COMO-FUNCIONA.md))
