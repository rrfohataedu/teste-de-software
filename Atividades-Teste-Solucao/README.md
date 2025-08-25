# Atividades de Teste — Projeto Base

Este projeto implementa as três atividades propostas nos slides:
1. **Caixa-Preta**: testes de alto nível para a `CalculatorBuggy`.
2. **Caixa-Branca**: testes unitários cobrindo uma função de ordenação com bug proposital (`SorterBuggy#selectionSort`).
3. **Caixa-Cinza**: testes de uma API simples de e‑commerce com conhecimento parcial do contrato (`/api/shop/**`).

## Como executar
- Requisitos: Java 17+, Maven 3.9+
- Rodar testes e gerar relatório de cobertura (JaCoCo):
```bash
mvn -q -DskipTests=false test
open target/site/jacoco/index.html
```

## Onde olhar
- **Caixa‑Preta**: `src/test/java/org/example/blackbox/CalculatorBlackBoxTest.java`  
  Baseado no *Plano de Teste Resumido* E1..E6 e B1..B9.
- **Caixa‑Branca**: `src/main/java/org/example/sort/SorterBuggy.java` e seu teste em `whitebox/SorterBuggyTest.java`.
- **Caixa‑Cinza**: `src/main/java/org/example/shop/ShopController.java` e `graybox/ShopApiGrayBoxTest.java`.

> Observação: alguns testes estão **falhando de propósito** para evidenciar defeitos descritos no plano (ex.: precedência, % e repetição do `=`). Ajuste os métodos da calculadora para fazê-los passar.
