# LojaDSL

Interpretador para uma linguagem simples de frente de caixa e regras de venda.

Projeto 02 da disciplina de Compiladores, UEPB.

**Equipe:** Alícia Mendes do Nascimento e Laryssa Rebeca de Almeida 

## Tecnologias

Java 21, Maven, ANTLR4 e Picocli.

## Como compilar

Linux ou Codespace:

```bash
./mvnw clean package
```

Windows:

```bash
.\mvnw.cmd clean package
```

## Como executar

Executar exibindo a árvore sintática (-v):

```bash
java -jar target/compiler.jar -v -i tests/valido_arvore.loja
```

Executar somente no terminal:

```bash
java -jar target/compiler.jar -i tests/valido_completo.loja
```

## Gramática e Recursos da LojaDSL

Tipos primitivos: int, float e string
Variáveis: declaração tipada (tipo ID = expressao;) e reatribuição (ID = expressao;)
Estruturas de controle: condicional (if (...) { ... } else { ... }) e repetição (while (...) { ... })
Comandos do domínio: cobrar(expressao); e alerta(expressao);
Operadores: aritméticos (+, -, *, /) e relacionais (>, <, >=, <=, ==, !=)
Etapas implementadas: análise léxica e sintática (LojaDSL.g4 + ErroListener), análise semântica (TabelaSimbolos + AnalisadorSemantico) e execução direta (InterpretadorLojaDSL)

## Casos de teste (tests/)

tests/valido_arvore.loja: programa válido enxuto para execução e visualização da árvore sintática (-v)
tests/valido_completo.loja: programa válido exercitando int, float, string, while, if/else, alerta e cobrar
tests/erro_lexico.loja: testa a detecção de erro léxico com indicação de linha e coluna
tests/erro_sintatico.loja: testa a detecção de erro sintático com indicação de linha e coluna
tests/erro_semantico.loja: testa a detecção de erro semântico (variável não declarada e incompatibilidade de tipos)

## Créditos

Feito a partir do template [antlr4_java_template](https://github.com/tiduswr/antlr4_java_template).