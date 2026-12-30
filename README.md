# Java Regex Engine (Lexer & AST)

A from-scratch regular expression frontend written in pure **Java**, currently implementing a **Lexer (Tokenizer)** and **AST node definitions** for regex syntax.

## Features Implemented

### Lexer (`Main.java`)
Tokenizes regex pattern strings into typed `Token` objects (`TokenType` enum) with position tracking:
- Literals & escape sequences (`\`, `\.`, `\+`, etc.)
- Wildcard (`.`) and anchors (`$`, `\b`, `\B`)
- Predefined character classes: `\d`, `\D`, `\w`, `\W`, `\s`, `\S`
- Character class ranges and negation (`[...]`, `-`)
- Groups & alternation: `(...)`, `(?:...)`, `|`, backreferences (`\1`, `\2`, …)
- Quantifiers & braces: `{`, `}`, `?`
- Lookahead / lookbehind markers: `(?=...)`, `(?!...)`

### AST Nodes (`ASTNode.java`)
Structured syntax tree classes ready for a parser and evaluator:
- `CharNode`, `DotNode`, `CharClassNode`, `PredefinedClassNode`
- `QuantifierNode` (supports min/max count and greedy flag)
- `ConcatNode`, `AlternationNode`
- `GroupNode`, `NonCapturingGroupNode`, `BackreferenceNode`
- `AnchorNode`, `LookaheadNode`, `LookbehindNode`

## Quick Start

Requires JDK 17+.

```bash
javac ASTNode.java Main.java
java Main
```

`Main.java` currently tokenizes the sample pattern:

```java
Lexer a = new Lexer("a\\d{1}(?:foo|bar)?");
ArrayList<Token> b = a.tokenize();
System.out.println(b);
```

## Roadmap

- [x] Lexer / Tokenizer (`TokenType` + `Lexer`)
- [x] AST Node hierarchy (`ASTNode.java`)
- [ ] Recursive-descent Parser (tokens → AST)
- [ ] NFA / Backtracking Matcher (AST → match evaluation)
- [ ] Unit tests for edge cases and nested groups
