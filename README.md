# Projeto do Compilador — Checkpoints 1 a 6

Este repositório contém o desenvolvimento modular do compilador para a disciplina de Construção de Compiladores. Cada etapa (checkpoint) é **autocontida**, permitindo a compilação, execução e testes isolados, mantendo histórico de regressão entre as fases.

---

## Estrutura do Repositório

```
construcao_compiladores/
├── README.md                      # Visão geral e instruções do projeto
├── .gitignore                     # Ignora binários compilados (out/, *.class, .idea)
│
├── cp1/                           # Checkpoint 1: Analisador Léxico (Scanner)
│   ├── automatos/                 # Diagramas dos AFDs (identificadores, strings)
│   ├── exemplos/                  # Exemplos de código para teste manual
│   ├── src/                       # Scanner, Token, TokenType, Estado, LexicalError, Main
│   ├── test/                      # ScannerTest (29 testes unitários)
│   ├── especificacao-lexica.md    # Especificação formal da linguagem léxica
│   ├── evidencia-testes.txt       # Evidência de execução da suíte de testes
│   └── log-uso-ia.md              # Log de transparência no uso de IA
│
├── cp2/                           # Checkpoint 2: Analisador Sintático LL(1) (Parser)
│   ├── exemplos/                  # Programas válidos e com erros sintáticos
│   ├── src/                       # Parser recursivo descendente com recuperação de erros
│   ├── test/                      # ParserTest (18 testes: válidos, inválidos, fuzzing)
│   ├── gramatica-first-follow.md  # Gramática livre de contexto, FIRST, FOLLOW e LL(1)
│   ├── evidencia-testes.txt       # Evidência de execução da suíte de testes
│   └── log-uso-ia.md              # Log de transparência no uso de IA
│
├── cp3/                           # Checkpoint 3: Árvore Sintática Abstrata (AST) e Visitors
│   ├── exemplos/                  # Imagem e modelo da árvore desenhada à mão
│   ├── src/
│   │   ├── ast/                   # Hierarquia de 20 nós da AST (Program, Stmt, Expr, etc.)
│   │   └── visitor/               # Interface Visitor<T>, TreePrinter, SourcePrinter
│   ├── test/
│   │   ├── AstTest.java           # Testes de AST: precedência, associatividade, ida e volta
│   │   ├── ParserTest.java        # Regressão sintática do CP2
│   │   ├── programas/             # Programas de entrada para testes da AST
│   │   └── esperado/              # Saídas textuais esperadas da árvore
│   ├── ast-design.md              # Decisões de projeto da AST e mapeamento sintático
│   └── log-uso-ia.md              # Log de transparência no uso de IA
│
├── cp4/                           # Checkpoint 4: Tabela de Símbolos e Passada de Identificação
    ├── exemplos/                  # Exemplos válidos de programas completos
    ├── src/
    │   ├── ast/                   # AST do CP3 com campo 'decl' em nós de uso (Id, Assign, Call)
    │   ├── symbols/               # SymbolTable, PilhaDeEscopos, Symbol, Categoria, ContextualError
    │   └── visitor/               # IdentificationVisitor, ResolutionPrinter, VisitorVazio
    ├── test/
    │   ├── SymbolTableTest.java   # Testes unitários isolados da PilhaDeEscopos (24 testes)
    │   ├── IdentificationTest.java# Testes da passada de identificação e decisões de escopo (14 testes)
    │   ├── AstTest.java           # Regressão do CP3 (19 testes)
    │   ├── ParserTest.java        # Regressão do CP2 (19 testes)
    │   ├── programas/             # Programas cobrindo as 5 decisões de escopo e casos de erro
    │   ├── esperado/              # Saídas esperadas (resolução e erros) escritas à mão
    │   └── regressao-cp3/         # Arquivos de teste de regressão do CP3
    ├── escopo-design.md           # Rastreamento de ambiente, Symbol e as 5 decisões de projeto
    └── log-uso-ia.md              # Log de transparência no uso de IA
│
├── cp5/                           # Checkpoint 5: Verificação de Tipos
    ├── exemplos/                  # Programas completos para teste manual
    ├── src/
    │   ├── ast/                   # AST decorada com tipos em expressões
    │   ├── symbols/               # Símbolos com tipo e assinatura das sub-rotinas
    │   ├── tipos/                 # RegrasDeTipos, TypeChecker, SempreRetorna e Verificador
    │   └── visitor/               # Visitors de AST, identificação e impressão
    ├── test/
    │   ├── RegrasTest.java        # Regras isoladas de operadores e compatibilidade
    │   ├── TipagemTest.java       # Verificação completa e 3000 programas aleatórios
    │   ├── IdentificationTest.java# Regressão da identificação do CP4
    │   ├── SymbolTableTest.java   # Regressão da tabela de símbolos do CP4
    │   ├── AstTest.java           # Regressão da AST do CP3
    │   ├── ParserTest.java        # Regressão do parser do CP2
    │   ├── programas/             # Casos das 11 decisões e cenários de tipagem
    │   ├── esperado/              # Saídas esperadas da verificação
    │   ├── regressao-cp3/         # Arquivos de regressão do CP3
    │   └── regressao-cp4/         # Arquivos de regressão do CP4
    ├── escopo-design.md           # Decisões de escopo herdadas do CP4
    └── log-uso-ia.md              # Log de transparência no uso de IA
│
└── cp6/                           # Checkpoint 6: Compilador completo e geração de código
    ├── build.sh                   # Compila o CP6 e executa o ponto de entrada
    ├── exemplos/                  # Programa completo para compilação manual
    ├── src/
    │   ├── codegen/               # Gerador de código C e controle de nomes
    │   └── CompiladorMain.java    # Frente do compilador completa
    ├── test/
    │   ├── CodeGeneratorTest.java # Testes do gerador e do fluxo completo
    │   └── programas/             # Casos de apresentação e regressão
    └── README.md                  # Instruções específicas da entrega final
```

---

## Como Compilar e Executar Cada Checkpoint

Requisitos: Java 11 ou superior (testado com JDK 25).

### Checkpoint 1 — Léxico
```bash
cd cp1
javac -encoding UTF-8 -d out src/*.java test/*.java
java -cp out ScannerTest
java -cp out Main exemplos/valido.txt
```

### Checkpoint 2 — Sintático
```bash
cd cp2
javac -encoding UTF-8 -d out src/*.java test/*.java
java -cp out ParserTest
java -cp out ParserMain exemplos/valido.txt
```

### Checkpoint 3 — AST & Visitors
```bash
cd cp3
javac -encoding UTF-8 -d out src/*.java src/ast/*.java src/visitor/*.java test/*.java
java -cp out AstTest
java -cp out ParserTest
java -cp out ParserMain exemplos/valido.txt --arvore
java -cp out ParserMain exemplos/valido.txt --fonte
```

### Checkpoint 4 — Tabela de Símbolos & Identificação
```bash
cd cp4
javac -encoding UTF-8 -d out src/*.java src/ast/*.java src/visitor/*.java src/symbols/*.java test/*.java

# Testes unitários da tabela de símbolos isolada (24 asserções)
java -cp out SymbolTableTest

# Testes da passada de identificação e das 5 decisões de escopo (14 asserções)
java -cp out IdentificationTest

# Testes de regressão contínua
java -cp out AstTest
java -cp out ParserTest

# Execução com exibição da resolução dos identificadores
java -cp out ParserMain test/programas/prog1-valido-sombreamento.txt --resolucao
```

### Checkpoint 5 — Verificação de Tipos
```bash
cd cp5
javac -encoding UTF-8 -d out src/*.java src/ast/*.java src/visitor/*.java src/symbols/*.java src/tipos/*.java test/*.java

# Regras isoladas de operadores, unários e compatibilidade
java -cp out RegrasTest

# Verificação completa dos programas e robustez aleatória
java -cp out TipagemTest

# Regressões contínuas dos checkpoints anteriores
java -cp out IdentificationTest
java -cp out SymbolTableTest
java -cp out AstTest
java -cp out ParserTest

# Execução manual com análise contextual e de tipos
java -cp out ParserMain exemplos/valido.txt
java -cp out ParserMain exemplos/valido.txt --tipos
java -cp out ParserMain exemplos/valido.txt --resolucao
```

### Checkpoint 6 — Compilador Completo & Geração de Código
```bash
cd cp6
./build.sh test/programas/apresentacao-variaveis.txt variaveis.c
./build.sh test/programas/apresentacao-funcao.txt funcao.c --executar

# Testes específicos da geração
javac -encoding UTF-8 -d out src/*.java src/ast/*.java src/visitor/*.java src/symbols/*.java src/tipos/*.java src/codegen/*.java test/*.java
java -cp out CodeGeneratorTest
```

O CP6 gera código C a partir da AST já identificada e tipada. O ponto de entrada `CompiladorMain` rejeita programas com erros léxicos/sintáticos ou semânticos antes da geração. Com `--executar`, o resultado C é compilado com `gcc` e executado.

Programas preparados para a apresentação:

- Erro léxico: `cp6/test/programas/apresentacao-erro-lexico.txt`
- Erro sintático: `cp6/test/programas/apresentacao-erro-sintatico.txt`
- Erro semântico: `cp6/test/programas/apresentacao-erro-semantico.txt`
- Variáveis globais e locais com `principal`: `cp6/test/programas/apresentacao-variaveis.txt`
- Função chamada pelo `principal`: `cp6/test/programas/apresentacao-funcao.txt`

No CP5, `Verificador.verifica(...)` executa a identificação (CP4) e a verificação de tipos (CP5) em uma única rodada. O programa é aceito quando não há erros contextuais; avisos não impedem a passagem para a geração de código. Os tipos das expressões são gravados na AST, em `Expr.tipo`, para uso das fases posteriores.

As regras implementadas abrangem:

- Tipos básicos `int`, `double`, `bool`, `char`, `string` e `void`.
- Operadores aritméticos, de resto, relacionais, igualdade e lógicos.
- Operadores unários de negativação e lógica.
- Conversão implícita segura de `int` para `double`.
- Compatibilidade em inicialização, atribuição, argumentos e `return`.
- Verificação de condições, chamadas, procedimentos e funções.
- Aridade e tipos dos argumentos.
- Uso de função/procedimento no contexto correto.
- Literal inteiro fora da faixa de 16 bits.
- Aviso para variável local que pode não possuir valor.
- Exigência de `return` em todos os caminhos das funções.
- Propagação de `ERRO` sem cascata de mensagens.

As 11 decisões documentadas pelos casos de teste do CP5 são: promoção `int` para `double`, conversão não automática entre `char` e `int`, uso limitado de `bool` em operações aritméticas, ausência de operadores sobre `string`, regras de igualdade, função usada como comando, recursão mútua, aridade e tipos de argumentos, retorno em todos os caminhos, ausência de sobrecarga e exigência de parênteses ao chamar sub-rotinas.

---

## Resumo dos Checkpoints

| Checkpoint | Foco Principal | Estrutura de Saída | Verificação |
| :--- | :--- | :--- | :--- |
| **CP1** | Reconhecimento de tokens com AFDs sem regex externo | Fluxo de `Token` com posição linha:coluna | 29 testes cobrindo maximal munch, literais, escapes e erros |
| **CP2** | Parser LL(1) recursivo descendente | Reconhecimento sintático com recuperação em modo pânico | 18 testes sintáticos e fuzzing com 5000 sequências aleatórias |
| **CP3** | Construção da AST e padrão Visitor | Nós semânticos desacoplados de pontuação; `TreePrinter` e `SourcePrinter` | 19 testes de AST, validação de associatividade e ida-e-volta |
| **CP4** | Análise contextual e tabela de símbolos | Decoração dos nós de uso com `Symbol` e relatório de erros semânticos | 76 testes no total (unitários, semânticos e regressão completa) |
| **CP5** | Verificação de tipos e regras semânticas | AST tipada, erros posicionais, avisos e compatibilidade de valores | Regras isoladas, programas documentados, regressões CP3/CP4 e 3000 programas aleatórios |
| **CP6** | Compilador completo e geração de código | Código C compilável e executável pelo `gcc` | Casos de apresentação, testes das fases anteriores e geração executável |

