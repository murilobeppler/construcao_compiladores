# Checkpoint 6 - Compilador Completo e Geracao de Codigo

O CP6 une as cinco fases anteriores em uma unidade completa:

1. Analise lexica
2. Analise sintatica
3. Construção da AST
4. Identificacao e resolucao de escopos
5. Verificacao de tipos
6. Geracao de codigo C like 

O objetivo do gerador nao e apenas imprimir uma representacao intermediaria: o compilador pode produzir e executar um programa C like valido.

## Compilar o CP6

```bash
cd cp6
javac -encoding UTF-8 -d out src/*.java src/ast/*.java src/visitor/*.java src/symbols/*.java src/tipos/*.java src/codegen/*.java test/*.java
```

## Executar o compilador

```bash
java -cp out CompiladorMain <arquivo-fonte> [arquivo-saida.c] [--executar]
```

Exemplos:

```bash
java -cp out CompiladorMain test/programas/apresentacao-variaveis.txt variaveis.c
java -cp out CompiladorMain test/programas/apresentacao-funcao.txt funcao.c --executar
```

Sem `arquivo-saida.c`, o resultado padrao e `programa.c`.

## Programas de apresentacao

- `test/programas/apresentacao-erro-lexico.txt`
- `test/programas/apresentacao-erro-sintatico.txt`
- `test/programas/apresentacao-erro-semantico.txt`
- `test/programas/apresentacao-variaveis.txt`
- `test/programas/apresentacao-funcao.txt`

Os tres primeiros devem ser rejeitados por fase. Os dois ultimos devem gerar C e executar.

## Testes

```bash
java -cp out RegrasTest
java -cp out TipagemTest
java -cp out CodeGeneratorTest
java -cp out ParserTest
java -cp out AstTest
java -cp out IdentificationTest
java -cp out SymbolTableTest
```
