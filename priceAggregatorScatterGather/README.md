# Agregador de preços de passagens aéreas (Scatter-Gather)

> Explicação da solução: [COMO-FUNCIONA.md](COMO-FUNCIONA.md)

## Objetivo

Simular um buscador de passagens aéreas, como o Skyscanner ou o Google Voos. O buscador consulta várias companhias aéreas ao mesmo tempo e devolve a melhor oferta dentro de um prazo rígido.

## Requisitos

1. Criar uma interface `AirlineService` e 5 implementações fictícias, por exemplo: Gol, Latam, Azul, American e Delta.
2. Cada serviço simula latência de rede com um `Thread.sleep` aleatório entre 200 ms e 4.000 ms.
3. Cada serviço tem 20% de chance de lançar `RuntimeException("API fora do ar")`.
4. Disparar a consulta nas 5 companhias ao mesmo tempo.
5. Definir um SLA (tempo máximo de espera) de 1.500 ms para cada consulta.
6. Uma companhia que der erro ou passar dos 1.500 ms deve ser ignorada em silêncio, retornando `Optional.empty()` ou um objeto vazio. Ela não pode cancelar as companhias que responderam a tempo.
7. No final, mostrar:
   - uma lista ordenada do menor para o maior preço, só com as companhias que responderam a tempo e sem erro;
   - um log avisando quais companhias falharam ou deram timeout.

## Critérios de aceite

- O tempo total de resposta do agregador nunca passa de cerca de 1.550 ms, mesmo que uma das APIs leve 4 segundos para responder.

## Como executar

Na raiz do repositório:

```bash
mvn package
java -cp priceAggregatorScatterGather/target/classes PriceAggregator
```

Cada execução sorteia novos tempos, falhas e preços, então o resultado muda a cada vez.

## Tópicos para pesquisar

- `CompletableFuture` `supplyAsync` com `Executor` customizado
- `CompletableFuture.allOf` e `join` de uma lista de futures
- `CompletableFuture` `orTimeout` x `completeOnTimeout`
- `CompletableFuture` `exceptionally` x `handle`
- Padrão Scatter-Gather em Java com `CompletableFuture`
