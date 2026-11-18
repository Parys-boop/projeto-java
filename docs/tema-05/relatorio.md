# Tema 05 — Teste unitário de controle de estoque

**Atividade prática de Integração e Entrega Contínua (DevOps)**

Projeto de e-commerce em Java · Execução em 18 de novembro de 2026

## Objetivo

Verificar se `ProdutoService.atualizarQuantidade` atualiza o estoque de um produto, aceita zero como limite válido e impede a gravação de quantidades negativas. Um teste unitário verifica o comportamento de uma unidade de código em isolamento. Neste caso, o serviço é instanciado com um repositório simulado, o que permite repetir os cenários sem iniciar o Spring ou acessar um banco de dados.

## Ferramentas

- **JUnit 5.** O modelo Jupiter identifica os testes com `@Test` e prepara um serviço e um mock novos para cada cenário com `@BeforeEach`. `assertEquals` compara a quantidade esperada com a obtida, e `assertThrows` confirma a exceção nos cenários inválidos. [Guia do JUnit 5](https://docs.junit.org/5.14.1/overview.html)
- **Mockito 5.20.0.** Substitui o `ProdutoRepository`, configura a resposta de `findById` e verifica as chamadas a `save` com `verify`. Nos casos inválidos, `never()` verifica que nenhuma gravação foi solicitada. [Documentação do Mockito](https://site.mockito.org/#how)
- **Maven e JDK 17.** O Maven Wrapper 3.3.4 usa o Maven 3.9.12 definido no projeto. O Surefire seleciona a classe do tema pela opção `-Dtest`. A execução foi feita no Windows, em PowerShell, com o Amazon Corretto 17.0.21.1. [Documentação do Maven Surefire](https://maven.apache.org/surefire/maven-surefire-plugin/examples/single-test.html)

O Spring Boot 4.0.3 resolve JUnit Jupiter 6.0.3 por padrão. A verificação adicional com JUnit 5.14.4 usa a mesma API Jupiter e aplica a versão apenas ao comando direcionado. A suíte completa usa a configuração do projeto, pois o teste de contexto com `@SpringBootTest` depende da `SpringExtension` do Spring Framework 7, que requer Jupiter 6 ou superior. [Documentação da SpringExtension](https://docs.spring.io/spring-framework/docs/7.0.6/javadoc-api/org/springframework/test/context/junit/jupiter/SpringExtension.html)

## Implementação e resultados por cenário

A branch `atividade/tema-05-controle-estoque` partiu de `origin/main` no commit `a284964`. Primeiro, foram executados os três testes existentes. Em seguida, o caso de estoque zero foi acrescentado à [classe ProdutoServiceTest](../../src/test/java/br/com/devops/devops/service/ProdutoServiceTest.java). Ele verifica o valor no instante em que o mock recebe `save`, confirma a chamada e confere a quantidade retornada.

| Cenário | Resultado esperado | Resultado obtido |
| --- | --- | --- |
| Produto existente, de 5 para 12 | Retornar o produto com 12 unidades e chamar `save`. | Retornou 12 e chamou `save`. |
| Produto existente, de 5 para 0 | Enviar estoque zero ao `save` e retornar o produto com zero unidades. | O mock recebeu o produto com zero e o serviço retornou zero. |
| Quantidade `-1` | Lançar `IllegalArgumentException` antes de consultar ou gravar o produto. | Lançou a exceção sem consultar o ID informado e sem chamar `save`. |
| Produto de ID 99 inexistente | Lançar `IllegalArgumentException` com a mensagem “Produto não encontrado” sem gravar. | Lançou a exceção com a mensagem esperada e sem chamar `save`. |

## Evidências e reprodução

| Execução | Testes | Falhas | Erros | Ignorados | Saída do terminal |
| --- | ---: | ---: | ---: | ---: | --- |
| Classe do tema antes da alteração | 3 | 0 | 0 | 0 | [Execução inicial](evidencias/01-teste-direcionado-inicial.txt) |
| Classe do tema após a alteração | 4 | 0 | 0 | 0 | [Execução final](evidencias/02-teste-direcionado-final.txt) |
| Suíte completa do projeto na raiz | 7 | 0 | 0 | 0 | [Suíte completa](evidencias/03-suite-completa.txt) |
| Classe do tema com JUnit 5.14.4 | 4 | 0 | 0 | 0 | [Execução com JUnit 5](evidencias/04-teste-direcionado-junit-5.txt) |

As quatro execuções terminaram com `BUILD SUCCESS` e código de saída 0. A suíte completa reuniu quatro testes de estoque, dois de pedido e um de carregamento do contexto Spring. Os avisos do OpenJDK e do Spring aparecem nas evidências. Não houve falhas pendentes.

Use estes comandos no PowerShell, na raiz do repositório, com `JAVA_HOME` apontando para um JDK 17.

```powershell
.\mvnw.cmd --version
.\mvnw.cmd "-Dtest=ProdutoServiceTest" test
.\mvnw.cmd test
```

Para reproduzir a verificação adicional com JUnit 5, execute apenas a classe do tema com a versão explícita.

```powershell
.\mvnw.cmd "-Dtest=ProdutoServiceTest" "-Djunit-jupiter.version=5.14.4" test
```
