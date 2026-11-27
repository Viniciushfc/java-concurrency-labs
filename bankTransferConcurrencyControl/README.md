# Transferências bancárias concorrentes

> Explicação da solução: [COMO-FUNCIONA.md](COMO-FUNCIONA.md)

## Objetivo

Mostrar, na prática, o que acontece com o saldo de contas bancárias quando várias threads fazem transferências ao mesmo tempo sem controle de concorrência. Depois, corrigir o problema com locks sem causar deadlock.

## Requisitos

1. Criar 10 contas. Cada conta tem um `id` (`UUID`) e um saldo inicial de 1000 (`BigDecimal`).
2. Uma transferência tira um valor da conta de origem e soma o mesmo valor na conta de destino.
3. A transferência deve ser recusada se a origem não tiver saldo suficiente. Nenhuma conta pode ficar com saldo negativo.
4. Executar 2000 transferências concorrentes de 1000, cada uma com origem e destino aleatórios e diferentes entre si. Use virtual threads.
5. Mostrar a soma de todos os saldos antes e depois das transferências, e quantas transferências deram certo ou falharam.
6. Implementar duas versões da conta:
   - **Sem thread safety:** nenhuma proteção. Serve para observar o problema.
   - **Thread-safe:** com locks. A soma total precisa ser a mesma antes e depois.
7. A versão thread-safe não pode ter deadlock. Duas transferências simultâneas A→B e B→A precisam terminar.

## Critérios de aceite

- Na versão sem thread safety, a soma total depois das transferências pode mudar. Dinheiro aparece ou some.
- Na versão thread-safe, a soma total depois é sempre 10000.
- A versão thread-safe nunca trava.

## Como executar

Na raiz do repositório:

```bash
mvn package
java -cp bankTransferConcurrencyControl/target/classes ConcurrencyControl
```

O programa roda as duas versões em sequência. A primeira é a versão sem thread safety.
