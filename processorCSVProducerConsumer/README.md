# Processador de CSV com produtor e consumidores

> Explicação da solução: [COMO-FUNCIONA.md](COMO-FUNCIONA.md)

## Objetivo

Processar um arquivo CSV grande de transações financeiras com o padrão produtor/consumidor. Uma thread lê o arquivo, várias threads processam as linhas, e a memória fica sob controle durante todo o processamento.

## Requisitos

1. Usar o arquivo `src/main/resources/transactions.csv`, com 500.000 transações e uma linha de cabeçalho:
   ```
   ID_TRANSACAO,CONTA_ORIGEM,CONTA_DESTINO,VALOR,STATUS
   ```
   `ID_TRANSACAO`, `CONTA_ORIGEM` e `CONTA_DESTINO` são `UUID`. `VALOR` é numérico. `STATUS` é `PAGO` ou `PENDENTE_PAGAMENTO`.
2. Ter **1 produtor**. Ele lê o arquivo linha a linha, ignora o cabeçalho e agrupa as linhas em lotes de 1000.
3. Ter **4 consumidores**. Cada um converte as linhas de um lote em `Transaction` e soma os valores.
4. Produtor e consumidores se comunicam por uma fila bloqueante com capacidade limitada. Quando a fila estiver cheia, o produtor espera.
5. Quando o arquivo terminar, todos os consumidores devem parar. Use uma *poison pill*.
6. Uma linha inválida deve ser ignorada e contada, sem interromper o processamento.
7. Usar `BigDecimal` para os valores.
8. No final, mostrar:
   - o total de linhas processadas;
   - o total de transações inválidas;
   - a soma financeira total;
   - o tempo gasto em milissegundos.

## Critérios de aceite

- O total de linhas processadas é 500.000, sem contar o cabeçalho.
- A soma total é a mesma em toda execução com o mesmo arquivo.
- O programa termina sozinho, sem nenhuma thread presa esperando a fila.

## Como executar

Na raiz do repositório:

```bash
mvn package
java -cp processorCSVProducerConsumer/target/classes Main
```

O CSV já está no repositório. Para gerar um novo, chame `CsvUtils.gerarCsvTransacoes()` com a raiz do repositório como diretório de trabalho. O caminho de saída é relativo a esse diretório.
