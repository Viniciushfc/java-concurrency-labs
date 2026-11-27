# Como funciona: transferências bancárias concorrentes

> Enunciado do exercício: [README.md](README.md)

## Visão geral

| Classe | Papel |
|---|---|
| [`AccountBankNoThreadSafe`](src/main/java/model/AccountBankNoThreadSafe.java) | Conta sem nenhuma proteção. Mostra o problema. |
| [`AccountBankThreadSafe`](src/main/java/model/AccountBankThreadSafe.java) | Conta protegida por `ReentrantLock`, com ordem fixa de locks. |
| [`RandomTransfers`](src/main/java/utils/RandomTransfers.java) | Cria as 10 contas e faz uma transferência aleatória de 1000. |
| [`ExecutorTransfers`](src/main/java/utils/ExecutorTransfers.java) | Dispara 2000 transferências em virtual threads e imprime os totais. |
| [`ConcurrencyControl`](src/main/java/ConcurrencyControl.java) | `main`: roda a versão sem proteção e depois a thread-safe. |

## Conceitos aplicados

### Race condition e lost update

Uma transferência faz "ler saldo, calcular, escrever saldo". Essa sequência não é atômica. Na versão sem proteção, duas threads podem fazer assim:

```
Thread 1: lê saldo de B = 1000
Thread 2: lê saldo de B = 1000
Thread 1: escreve B = 1000 + 1000 = 2000
Thread 2: escreve B = 1000 + 1000 = 2000   ◄── a escrita da Thread 1 se perdeu
```

As duas origens foram debitadas, mas o destino recebeu só um crédito: dinheiro sumiu. O caso contrário também acontece. Duas threads leem o mesmo saldo da origem, as duas passam na checagem de saldo, e dinheiro é criado. Por isso o total final da versão sem proteção muda a cada execução.

### `ReentrantLock` por conta

Cada `AccountBankThreadSafe` tem o próprio `Lock`. Uma transferência trava a conta de origem e a de destino antes de ler ou alterar qualquer saldo. Assim, "checar saldo, debitar e creditar" vira uma operação atômica do ponto de vista das outras threads.

O lock é por conta, não global. Transferências entre pares de contas diferentes (A→B e C→D) rodam em paralelo sem esperar uma pela outra.

O lock é **reentrante**: a thread que já tem o lock consegue pegá-lo de novo. Isso é necessário porque `transfer` chama `getBalance()` no destino, e `getBalance()` também trava a conta. Com um lock não reentrante, a thread travaria esperando por ela mesma.

Os `unlock()` ficam em blocos `finally`. Assim o lock é liberado mesmo quando a transferência lança exceção por saldo insuficiente.

### Deadlock e ordem global de locks

Sem uma ordem fixa, isto trava para sempre:

```
Thread 1 (A→B): trava A, espera B
Thread 2 (B→A): trava B, espera A
```

A solução é que todas as threads peguem os locks na mesma ordem. O código compara os `UUID` e sempre trava primeiro a conta de menor `id`:

```java
AccountBankThreadSafe firstLock  = this.id.compareTo(destino.id) < 0 ? this : destino;
AccountBankThreadSafe secondLock = this.id.compareTo(destino.id) < 0 ? destino : this;
```

Com isso, A→B e B→A tentam travar a mesma conta primeiro. Uma das threads espera a outra terminar, e o ciclo de espera nunca se forma. Por isso o `id` é `final`: se ele mudasse durante a execução, a ordem dos locks poderia mudar e o deadlock voltaria.

### Encapsulamento como proteção

Na versão thread-safe, `setBalance` é `private` e não existe `setId`. O saldo só muda dentro de `transfer`, que sempre tem os dois locks. Se `setBalance` fosse público, qualquer código de fora poderia alterar o saldo sem lock e furar toda a proteção.

### Virtual threads

`Executors.newVirtualThreadPerTaskExecutor()` (Java 21) cria uma virtual thread por task. Virtual threads são leves, então criar 2000 delas custa pouco. O `try-with-resources` chama `close()`, que espera todas as tasks terminarem antes de somar os saldos.

### Exceções dentro de `submit`

Uma exceção lançada dentro de `executor.submit(...)` não aparece no console. Ela fica guardada no `Future`, e ninguém lê esse `Future`. Para não perder essa informação, cada task captura a exceção e incrementa um contador `AtomicInteger`: `succeeded` ou `failed`. O `AtomicInteger` é seguro para incremento concorrente sem lock.

### `BigDecimal` para dinheiro

`BigDecimal` representa valores decimais sem erro de arredondamento, o que `double` não garante. Ele também é imutável: `add` e `subtract` devolvem um objeto novo.

## Resultado de uma execução

```
Totality before executor: 10000
Transfers succeeded: 1868 | failed: 132
Totality after executor: 32000          ◄── sem thread safety: 22000 criados do nada
-------------------------------------------
Totality before executor: 10000
Transfers succeeded: 444 | failed: 1556
Totality after executor: 10000          ◄── thread-safe: total preservado
```

Na versão thread-safe, muitas transferências falham. `RandomTransfers` escolhe uma origem com saldo maior que zero, mas faz isso **fora** do lock. Até a transferência pegar o lock, outra thread pode ter zerado aquela conta. A checagem de saldo dentro do lock recusa essa transferência, e é ela que garante que nenhum saldo fique negativo. Na versão sem proteção, quase todas "dão certo" porque as checagens leem saldos desatualizados.

## Correções feitas no código (e por quê)

1. **Exceções das tasks sumiam.** O resultado das transferências não aparecia em lugar nenhum. Correção: contadores `succeeded` e `failed`.
2. **`setBalance` público sem lock** na versão thread-safe. Correção: o método virou `private`.
3. **`id` mutável (`setId`)** na versão thread-safe, mesmo sendo a base da ordem dos locks. Correção: `id` virou `final` e `setId` foi removido.
