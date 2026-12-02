# Como funciona: agregador de preços de passagens aéreas (Scatter-Gather)

> Enunciado do exercício: [README.md](README.md)

## Visão geral

| Classe | Papel |
|---|---|
| [`AirlineService`](src/main/java/service/contract/AirlineService.java) | Contrato de uma companhia: `getName()` e `getAmount()`. |
| [`AbstractAirLineService`](src/main/java/service/impl/AbstractAirLineService.java) | Simula a API: espera de 200 a 4000 ms, falha em 20% das vezes e devolve um preço aleatório. |
| [`Gol`](src/main/java/service/impl/Gol.java), [`Latam`](src/main/java/service/impl/Latam.java), [`Azul`](src/main/java/service/impl/Azul.java), [`American`](src/main/java/service/impl/American.java), [`Delta`](src/main/java/service/impl/Delta.java) | As 5 companhias. Cada uma só define o próprio nome. |
| [`PriceAggregator`](src/main/java/PriceAggregator.java) | `main`: dispara as 5 consultas, aplica o SLA, junta as respostas e imprime as ofertas ordenadas. |

## Fluxo

```
                      pool fixo de 5 threads
                 ┌──► Gol      ──► orTimeout(1500) ──► handle ─┐
                 ├──► Latam    ──► orTimeout(1500) ──► handle ─┤
PriceAggregator ─┼──► Azul     ──► orTimeout(1500) ──► handle ─┼──► join ──► descarta vazios ──► ordena por preço
   (SCATTER)     ├──► American ──► orTimeout(1500) ──► handle ─┤                (GATHER)
                 └──► Delta    ──► orTimeout(1500) ──► handle ─┘
                                                          │
                                   log [TIMEOUT] ou [FAILURE] e Optional.empty()

no fim: executor.shutdownNow() interrompe as threads que ainda estão dormindo
```

## Conceitos aplicados

### Thread e pool de threads

Uma **thread** é uma linha de execução. Por padrão, o programa roda numa thread só, a thread `main`, e faz uma coisa de cada vez. Se ela consultar as 5 companhias em sequência, o tempo total é a soma das esperas: até 5 × 4000 ms = 20 s.

Com uma thread por consulta, as 5 esperas acontecem ao mesmo tempo. O tempo total passa a ser o da consulta mais lenta.

Criar threads com `new Thread(...)` funciona, mas é trabalhoso: você precisa iniciar, esperar e tratar o erro de cada uma. Um **pool** (`ExecutorService`) é um grupo de threads prontas que recebe tarefas e as executa. O código usa um pool fixo com uma thread por companhia:

```java
ExecutorService executor = Executors.newFixedThreadPool(airlines.size());
```

Com 5 threads para 5 consultas, nenhuma consulta fica na fila. Isso importa aqui porque o prazo de 1500 ms começa a contar quando a consulta é disparada, não quando ela começa a rodar.

### Padrão Scatter-Gather

O padrão tem duas fases:

- **Scatter (espalhar):** enviar a mesma pergunta para vários serviços ao mesmo tempo.
- **Gather (coletar):** juntar as respostas que chegaram dentro do prazo e montar um resultado.

Uma resposta lenta ou com erro não derruba as outras. No código, o scatter é o `map(airline -> query(airline, executor))`. O gather é o `join`, seguido de `flatMap(Optional::stream)` e `sorted`.

### `CompletableFuture` e `supplyAsync` com `Executor` próprio

Um `CompletableFuture` é um "recibo" de um resultado que ainda vai ficar pronto. `supplyAsync` executa uma função em outra thread e devolve esse recibo na hora, sem esperar:

```java
CompletableFuture.supplyAsync(() -> new Quote(airline.getName(), airline.getAmount()), executor)
```

O segundo argumento escolhe o pool. Sem ele, o Java usa o `ForkJoinPool.commonPool()`. Esse pool tem cerca de "número de núcleos - 1" threads e é compartilhado com o resto da JVM. Ele foi feito para cálculo, não para tarefas que ficam bloqueadas em `Thread.sleep` ou em I/O. Numa máquina com 4 núcleos, ele tem 3 threads: 3 consultas rodariam e 2 ficariam na fila, com o prazo já correndo. (Com menos de 2 threads nesse pool, o `CompletableFuture` deixa o pool de lado e cria uma thread nova por tarefa.)

Diferente do `Future` dos outros desafios, o `CompletableFuture` permite encadear passos (`orTimeout`, `handle`) que rodam quando o resultado fica pronto, sem bloquear a thread `main`.

### `orTimeout` x `completeOnTimeout`

Os dois métodos põem um prazo na future. A diferença é o que acontece quando o prazo acaba:

| Método | Quando o prazo acaba, a future... |
|---|---|
| `orTimeout(1500, MILLISECONDS)` | termina **com erro**, uma `TimeoutException`. |
| `completeOnTimeout(valor, 1500, MILLISECONDS)` | termina **com sucesso**, com o valor reserva. |

O código usa `orTimeout` porque o enunciado pede um log que diga quem deu timeout. Com `completeOnTimeout(Optional.empty(), ...)`, um timeout ficaria igual a qualquer outra resposta vazia.

**Atenção:** nenhum dos dois para a tarefa. O prazo só libera quem espera a future. A thread continua dormindo até o fim do `Thread.sleep`. Veja [Interrupção e `shutdownNow()`](#interrupção-e-shutdownnow).

### `exceptionally` x `handle`

| Método | Quando roda | Recebe | Pode mudar o tipo do resultado? |
|---|---|---|---|
| `exceptionally(fn)` | só em erro | o erro | não |
| `handle(fn)` | sempre | o resultado e o erro (um dos dois é `null`) | sim |

O código usa `handle` para transformar qualquer desfecho em `Optional<Quote>`:

- sucesso: `Optional.of(quote)`;
- erro ou timeout: grava o log e devolve `Optional.empty()`.

Com isso, o gather nunca recebe exceção, só `Optional` cheio ou vazio.

O erro chega de dois jeitos. Uma exceção lançada dentro do `supplyAsync` chega embrulhada numa `CompletionException`. A `TimeoutException` do `orTimeout` chega sem embrulho, porque completa a própria future. Por isso o código tira o embrulho antes de verificar o tipo:

```java
Throwable cause = error instanceof CompletionException ? error.getCause() : error;
```

### `join` e `allOf`

`join()` bloqueia a thread que chamou até a future terminar e devolve o valor. Ele faz o mesmo que `get()`, mas lança exceção não verificada (`unchecked`), o que permite usá-lo dentro de um `stream`.

O código chama `join` em cada future, uma depois da outra. Isso não soma os tempos, porque as 5 consultas já estão rodando em paralelo. O primeiro `join` espera até 1500 ms, e nesse tempo as outras também terminaram.

`CompletableFuture.allOf(...)` devolve uma future que termina quando todas terminam. Ela não traz os resultados, então ainda é preciso chamar `join` em cada uma. O `allOf` é útil para encadear um passo sem bloquear (`allOf(...).thenApply(...)`). Num `main` que só espera e imprime, o `join` direto basta.

### Interrupção e `shutdownNow()`

Java não tem como matar uma thread à força. O mecanismo é a **interrupção**: um pedido para a thread parar. Métodos que bloqueiam, como `Thread.sleep`, respondem ao pedido lançando `InterruptedException`.

Depois de imprimir o resultado, o código chama `executor.shutdownNow()`, que interrompe todas as threads do pool. Sem isso, o `close()` do `try-with-resources` esperaria as threads atrasadas terminarem. O resultado sairia em 1,5 s, mas o programa só encerraria em até 4 s.

Ao receber a `InterruptedException`, o `AbstractAirLineService` restaura o sinal de interrupção com `Thread.currentThread().interrupt()` e lança uma `RuntimeException`. Restaurar o sinal é a convenção: quem estiver mais acima na pilha ainda consegue ver que a thread foi interrompida.

### `ThreadLocalRandom`

Um `Random` compartilhado é seguro entre threads, mas as threads disputam a mesma semente interna. `ThreadLocalRandom.current()` dá a cada thread o próprio gerador, sem disputa.

### `record Quote`

`Quote` significa cotação: o nome da companhia e o preço. Ele existe para o preço não perder a origem depois da ordenação. Um `record` gera sozinho o construtor, os métodos `airline()` e `amount()`, e `equals`, `hashCode` e `toString`. Os campos são finais, então o objeto não muda depois de criado e pode passar de uma thread para outra sem proteção.

## Resultado de uma execução

```
[FAILURE] Latam: API down
[TIMEOUT] Azul exceeded 1500 ms
[TIMEOUT] Delta exceeded 1500 ms
Offers (lowest to highest):
  American -> R$ 1494.15
  Gol -> R$ 1965.19
Total time: 1519 ms
```

Uma companhia falhou e duas passaram do prazo, mesmo assim o agregador respondeu em 1519 ms. Em 5 execuções seguidas, o tempo ficou entre 1516 e 1552 ms. O valor mais alto veio da JVM ainda fria: criar o pool e carregar as classes acontece antes de o prazo começar a contar.

## Correções feitas no código (e por quê)

1. **A chance de erro era 100%, não 20%.** `random.nextDouble() < (n / 0.20)` dá `< 25` com 5 companhias, e `nextDouble()` é sempre menor que 1. Correção: `random.nextDouble() < 0.20`.
2. **O erro só podia acontecer quando a espera passava de 1500 ms.** Correção: os 20% valem para toda consulta.
3. **O serviço media o próprio timeout.** Quem controla o SLA é o agregador, com `orTimeout`. Correção: a medição saiu do serviço.
4. **A classe abstrata não implementava `AirlineService`, e o método de consulta era `private`.** Ninguém conseguia chamá-lo. Correção: `AbstractAirLineService implements AirlineService` e a consulta virou `getAmount()`.
5. **`nextInt(200, 4000)` nunca sorteava 4000**, porque o limite superior é exclusivo. Correção: `nextInt(200, 4001)`.
6. **O parâmetro era uma lista de `Map`**, mas cada serviço devolve só o próprio preço. Correção: `getAmount()` sem parâmetros, devolvendo um `BigDecimal`.
