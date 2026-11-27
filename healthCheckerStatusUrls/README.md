# Health Checker de URLs: sequencial x multithread

> Explicação da solução: [COMO-FUNCIONA.md](COMO-FUNCIONA.md)

## Objetivo

Verificar o status HTTP de uma lista de URLs de duas formas, sequencial e multithread, e medir quanto a concorrência acelera um trabalho limitado por I/O de rede.

## Requisitos

1. Ler a lista de URLs do arquivo `src/main/resources/urls.txt`. Cada linha tem uma URL seguida de vírgula.
2. Limpar cada linha: remover a vírgula, remover espaços e ignorar linhas vazias.
3. Fazer uma requisição `GET` para cada URL com timeout de 5 segundos.
4. Para cada URL, mostrar o status code da resposta ou informar que a URL falhou.
5. Uma URL inválida, inacessível ou lenta não pode derrubar o programa. A lista contém URLs com problemas de propósito:
   - URL malformada (`htp://`, `https//`, espaço no meio, porta inválida);
   - domínio que não existe;
   - IP reservado ou inválido;
   - porta fechada;
   - resposta mais lenta que o timeout (`https://httpbin.org/delay/10`).
6. Implementar duas versões:
   - **Sequencial:** uma requisição por vez, na thread principal.
   - **Multithread:** requisições em paralelo com um pool fixo de 10 threads.
7. Medir o tempo de cada versão e mostrar um comparativo com o ganho da versão multithread sobre a sequencial.

## Critérios de aceite

- As duas versões verificam as mesmas URLs e mostram o mesmo resultado para cada uma.
- A versão multithread é bem mais rápida que a sequencial.
- Nenhuma lista ou outro estado é escrito por várias threads ao mesmo tempo sem proteção.

## Como executar

Na raiz do repositório:

```bash
mvn package
java -cp healthCheckerStatusUrls/target/classes CompareModels      # roda as duas versões e compara
java -cp healthCheckerStatusUrls/target/classes SequencialRequest  # só a versão sequencial
java -cp healthCheckerStatusUrls/target/classes MultiThreadRequest # só a versão multithread
```

O programa faz requisições reais para a internet. A versão sequencial leva cerca de 1 minuto.
