# Como funciona: Health Checker de URLs

> Enunciado do exercício: [README.md](README.md)

## Visão geral

| Classe | Papel |
|---|---|
| [`SanitizeUrlsTxt`](src/main/java/SanitizeUrlsTxt.java) | Lê `urls.txt` do classpath e devolve a lista de URLs limpas. |
| [`GetRequestService`](src/main/java/GetRequestService.java) | Faz o `GET` e devolve `Optional<HttpResponse>`. Uma falha vira `Optional.empty()`. |
| [`SequencialRequest`](src/main/java/SequencialRequest.java) | Percorre as URLs uma a uma na thread principal. |
| [`MultiThreadRequest`](src/main/java/MultiThreadRequest.java) | Envia uma task por URL para um pool de 10 threads. |
| [`Benchmark`](src/main/java/utils/Benchmark.java) | Mede o tempo de uma task e imprime o comparativo. |
| [`CompareModels`](src/main/java/CompareModels.java) | Roda as duas versões e compara os tempos. |

## Fluxo

```
urls.txt ──► utils.SanitizeUrlsTxt ──► List<String>
                                     │
             ┌───────────────────────┴───────────────────────┐
             ▼                                               ▼
     SequencialRequest                              MultiThreadRequest
     for url: getSync(url)                          for url: pool.submit(getSync(url))
     (espera cada resposta)                         (até 10 requisições ao mesmo tempo)
             │                                               │
             ▼                                               ▼
     imprime status ou falha                        thread principal lê os Futures
                                                    na ordem e imprime status ou falha
```

## Conceitos aplicados

### Trabalho limitado por I/O

Uma requisição HTTP passa quase todo o tempo esperando a rede, não usando CPU. Na versão sequencial, cada espera se soma: a URL com `delay/2` custa 2 segundos e cada URL que estoura o timeout custa 5 segundos. Com 10 threads, essas esperas acontecem em paralelo. Por isso o ganho é grande mesmo com poucos núcleos de CPU.

### `ExecutorService` com pool fixo

`Executors.newFixedThreadPool(10)` cria 10 threads reutilizáveis. Cada `submit` coloca uma task numa fila interna, e as 10 threads consomem essa fila. O limite de 10 controla quantas conexões ficam abertas ao mesmo tempo.

O pool está num `try-with-resources`. Desde o Java 19, `ExecutorService` é `AutoCloseable`, e o `close()` espera todas as tasks terminarem antes de liberar as threads.

### `Future` para coletar resultados sem estado compartilhado

`submit` devolve um `Future<Optional<HttpResponse<String>>>`. A lista de `Future` é preenchida só pela thread principal. Depois, a thread principal chama `future.get()` na mesma ordem das URLs e bloqueia até cada resultado ficar pronto.

As threads do pool não escrevem em nenhuma estrutura compartilhada. Cada task só devolve o próprio resultado. Por isso não há race condition e não é preciso usar lock nem coleção concorrente.

### `HttpClient` compartilhado

O `HttpClient` é imutável e thread-safe. Uma única instância (`CLIENT`) atende todas as requisições e todas as threads, e reaproveita conexões e configuração. Criar um cliente por requisição desperdiça recursos.

### Falha como valor (`Optional`)

`getSync` captura qualquer exceção (URL malformada, DNS, conexão recusada, timeout, TLS) e devolve `Optional.empty()`. Quem chama decide o que fazer com `ifPresentOrElse`: imprime o status code ou `Failed URL`. Assim, uma URL ruim nunca interrompe o loop nem derruba uma thread do pool.

### Timeout por requisição

`HttpRequest.timeout(Duration.ofSeconds(5))` limita o tempo de espera da resposta. Sem esse limite, uma URL lenta prenderia uma thread por tempo indeterminado.

## Resultado de uma execução

```
Sequencial      55054ms  1,00x
MultiThread      7017ms  7,85x
```

Nessa execução, 59 URLs responderam e 41 falharam, nas duas versões. Os tempos mudam a cada execução porque dependem da rede.

## Correções feitas no código (e por quê)

Estes erros apareceram na primeira versão. Eles são comuns e vale revisar o motivo de cada um:

1. **O multithread rodava em sequência.** O código enviava uma única task ao pool, e essa task percorria todas as URLs. Além disso, chamava `.get()` logo depois de cada `sendAsync`, então esperava cada resposta antes de enviar a próxima. Na prática, só 1 das 10 threads trabalhava. Correção: enviar uma task por URL.
2. **`ArrayList` compartilhado entre threads.** Com várias threads, `ArrayList.add` concorrente pode perder elementos ou lançar exceção. Correção: cada task devolve o próprio resultado por um `Future`, e só a thread principal lê.
3. **Um `HttpClient` por requisição.** Correção: um cliente estático compartilhado.
4. **Falhas tratadas de jeitos diferentes.** O sequencial ignorava falhas sem avisar, e o multithread imprimia. Correção: as duas versões imprimem `Failed URL` do mesmo jeito.
5. **`map` com efeito colateral em `SanitizeUrlsTxt`.** O stream usava `map` para adicionar itens a uma lista externa e descartava o resultado. Correção: o stream transforma, filtra linhas vazias e devolve a lista com `toList()`.

## Ponto de atenção: SSL inseguro

`insecureSslContext()` aceita qualquer certificado. Isso evita falhas de certificado neste laboratório, mas desliga a proteção contra ataques man-in-the-middle. **Nunca use isso em código de produção.** Mesmo assim, `https://wrong.host.badssl.com` falha, porque o `HttpClient` continua verificando se o hostname bate com o certificado.
