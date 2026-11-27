# Como funciona: processador de CSV com produtor e consumidores

> Enunciado do exercício: [README.md](README.md)

## Visão geral

| Classe | Papel |
|---|---|
| [`Main`](src/main/java/Main.java) | Monta a fila, o produtor e os 4 consumidores, e imprime o resultado. |
| [`Transaction`](src/main/java/model/Transaction.java) | `record` imutável de uma transação. |
| [`TransactionMapper`](src/main/java/mapper/TransactionMapper.java) | Converte uma linha do CSV em `Transaction`. Lança `IllegalArgumentException` se a linha for inválida. |
| [`CsvUtils`](src/main/java/utils/CsvUtils.java) | Gera o `transactions.csv` com 500.000 transações aleatórias. Não é chamado pelo `Main`. |

## Fluxo

```
                              ArrayBlockingQueue<List<String>>
                                      (capacidade 1)
transactions.csv ──► Produtor ──► [ lote de 1000 linhas ] ──► Consumidor 1 ─┐
                     (1 thread)                           ├─► Consumidor 2 ─┤
                                                          ├─► Consumidor 3 ─┼─► Future<BigDecimal>
                                                          └─► Consumidor 4 ─┘        │
                     fim do arquivo:                                                 ▼
                     4 × POISON_PILL ──────────────────────►              Main soma os 4 resultados
```

## Conceitos aplicados

### Produtor/consumidor

A leitura do arquivo é sequencial: só uma thread consegue ler um `BufferedReader` de forma ordenada. O parse e a soma das linhas podem ser feitos em paralelo. O padrão separa os dois trabalhos: o produtor só lê, e os consumidores só processam.

### Fila bloqueante e backpressure

`ArrayBlockingQueue` tem tamanho fixo e é thread-safe:

- `put()` bloqueia o produtor quando a fila está cheia.
- `take()` bloqueia o consumidor quando a fila está vazia.

Com capacidade 1, o produtor só lê o próximo lote depois que um consumidor pegou o anterior. Isso é *backpressure*: o produtor nunca carrega o arquivo inteiro na memória. Em qualquer momento existem, no máximo, alguns lotes de 1000 linhas em memória, não 500.000.

### Lotes em vez de linhas

Cada passagem pela fila tem um custo de sincronização. Com lotes de 1000 linhas, a fila recebe 500 operações em vez de 500.000.

### Poison pill

Um consumidor bloqueado em `take()` não sabe que o arquivo acabou. Ao terminar, o produtor coloca na fila uma pill por consumidor: 4 pills para 4 consumidores. Cada consumidor que recebe uma pill devolve a própria soma e termina.

A pill é a constante `END_CSV_POISON_PILL = List.of()`, comparada por **identidade** (`==`), não por `equals`. O produtor nunca envia um lote vazio, então nenhum lote real é confundido com a pill.

As pills são enviadas num bloco `finally`. Se a leitura do arquivo falhar no meio, os consumidores recebem a pill mesmo assim e não ficam presos para sempre.

### Estado local em vez de estado compartilhado

Cada consumidor soma numa variável local, `soma`, e devolve o valor pelo próprio `Future<BigDecimal>`. A thread principal junta as 4 somas no final. Como nenhuma thread escreve na soma de outra, a soma não precisa de lock.

O único estado compartilhado é o contador de linhas inválidas. Ele é um `AtomicLong`, seguro para `incrementAndGet()` concorrente.

### `Future` para resultado e sincronização

`tarefaProducer.get()` espera o produtor terminar e devolve o total de linhas lidas. Depois, `f.get()` espera cada consumidor terminar. O `get()` é, ao mesmo tempo, a forma de receber o resultado e de esperar a thread acabar.

### Linha inválida não derruba o consumidor

`TransactionMapper` lança `IllegalArgumentException` quando uma linha não tem 5 colunas. `UUID.fromString` também lança essa exceção, e `new BigDecimal` lança `NumberFormatException`, que é subclasse dela. O consumidor captura a exceção, incrementa o contador e segue para a próxima linha.

### `record` e `BigDecimal`

`Transaction` é um `record`: imutável, com construtor, getters, `equals` e `hashCode` gerados. `BigDecimal` soma valores monetários sem erro de arredondamento.

## Resultado de uma execução

```
Total de linhas processadas: 500000
Transações inválidas ignoradas: 0
Soma financeira total: 14993876405
Tempo gasto: 292 ms
```

## Observações

- `TransactionMapper.mapperLinesCsvByTransaction` (versão para lista) não é usado pelo `Main`.
- O `transactions.csv` tem cerca de 62 MB.
