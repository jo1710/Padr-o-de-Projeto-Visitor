# Padrão Visitor - Trabalho de Engenharia de Software

## 1. Introdução

O **Visitor** é um padrão de projeto **comportamental** (behavioral pattern), catalogado pelo GoF (Gang of Four). Seu objetivo é permitir que novas operações sejam adicionadas a uma hierarquia de objetos **sem modificar as classes desses objetos**.

## 2. Problema que resolve

Imagine uma hierarquia de classes consolidada (como os itens de um acervo: `Livro`, `Revista`, `DVD`). Com o tempo, surgem novas operações que precisam ser executadas sobre esses objetos — calcular preço total, gerar relatórios, exportar para XML, aplicar descontos. Se cada nova operação for adicionada diretamente nas classes existentes, essas classes acumulam responsabilidades que não são delas, violando o Princípio da Responsabilidade Única.

O Visitor resolve isso ao:

- Extrair cada nova operação para uma classe separada, o **visitante**.
- Manter as classes dos elementos estáveis, com um único método `accept(visitor)`.
- Permitir adicionar quantas operações novas forem necessárias criando novos visitantes, sem tocar nos elementos existentes.

## 3. Estrutura do padrão

| Elemento | Papel |
|---|---|
| **Visitor** (interface) | Declara um método `visit` para cada tipo de elemento concreto da hierarquia. |
| **ConcreteVisitor** | Implementa a interface Visitor, definindo o comportamento específico para cada tipo de elemento. |
| **Element** (interface) | Declara o método `accept(visitor)`, que recebe um visitante e delega a ele a execução. |
| **ConcreteElement** | Implementa a interface Element. No `accept`, chama `visitor.visit(this)` — esse mecanismo se chama **double dispatch**. |
| **Cliente (ObjectStructure)** | Mantém a coleção de elementos e os percorre, passando um visitante concreto para cada `accept`. |

### Double Dispatch

O ponto central do Visitor é o **double dispatch**: a operação executada depende de *dois* tipos em tempo de execução — o tipo do visitante (qual operação realizar) e o tipo do elemento (sobre qual objeto). Em linguagens com dispatch simples (como Java e Python), isso é simulado pelo elemento chamando `visitor.visit(this)` dentro de `accept`, forçando a resolução do método correto.

## 4. Exemplos de código

Este repositório contém dois exemplos equivalentes do padrão Visitor, em linguagens diferentes:

- `Main.java` — Acervo de uma biblioteca (Livros, Revistas e DVDs)
- `visitor.py` — Mesmo acervo, em Python

Ambos implementam dois visitantes:
1. **`CalculadorDePreco`** — percorre o acervo e acumula o valor total.
2. **`RelatorioInventario`** — percorre o acervo e gera um relatório formatado.

### 4.1 Exemplo em Java (`Main.java`)

Implementa o padrão de forma **clássica/explícita**, com interfaces próprias:

- `Visitor` — interface com um `visit` sobrecarregado para cada elemento
- `ItemAcervo` — interface com `accept(Visitor)`
- `Livro`, `Revista`, `DVD` — elementos concretos
- `CalculadorDePreco`, `RelatorioInventario` — visitantes concretos

**Como funciona:**

1. Cada elemento concreto implementa `accept(Visitor visitor)`, chamando `visitor.visit(this)`.
2. A sobrecarga de `visit` no visitante garante que o método correto seja chamado para cada tipo de elemento.
3. O cliente (`Main`) percorre a lista de itens e chama `item.accept(visitante)` para cada um.
4. Para adicionar uma nova operação (ex: exportar para CSV), basta criar um novo `ConcreteVisitor` — nenhuma classe existente precisa ser alterada.

**Saída esperada:**
```
=== INVENTÁRIO DO ACERVO ===
[LIVRO]   Clean Code                     | Autor: Robert C. Martin     | R$ 89.90
[LIVRO]   Design Patterns                | Autor: GoF                  | R$ 120.00
[REVISTA] Ciência Hoje                   | Edição: 47                  | R$ 15.50
[REVISTA] IEEE Spectrum                  | Edição: 312                 | R$ 28.00
[DVD]     2001: A Space Odyssey          | Duração: 141 min            | R$ 35.00
[DVD]     The Matrix                     | Duração: 136 min            | R$ 29.90

Valor total do acervo: R$ 318.30
```

### 4.2 Exemplo em Python (`visitor.py`)

Implementa o padrão usando **classes abstratas** (`ABC` e `@abstractmethod`) para expressar as interfaces, seguindo as convenções idiomáticas do Python:

- `Visitor` (ABC) — classe abstrata com métodos `visit_livro`, `visit_revista`, `visit_dvd`
- `ItemAcervo` (ABC) — classe abstrata com método `accept`
- `Livro`, `Revista`, `DVD` — elementos concretos
- `CalculadorDePreco`, `RelatorioInventario` — visitantes concretos

**Como funciona:**

1. Como Python não suporta sobrecarga de métodos, cada método do visitante tem um nome distinto (`visit_livro`, `visit_revista`, `visit_dvd`).
2. Cada elemento concreto chama o método correspondente em `accept`: `visitor.visit_livro(self)`, por exemplo.
3. O restante do mecanismo é idêntico ao Java: o cliente percorre o acervo e chama `item.accept(visitante)`.
4. `@abstractmethod` garante que todo visitante concreto implemente os três métodos, evitando erros silenciosos.

**Saída esperada:**
```
=== INVENTÁRIO DO ACERVO ===
[LIVRO]   Clean Code                     | Autor: Robert C. Martin     | R$ 89.90
[LIVRO]   Design Patterns                | Autor: GoF                  | R$ 120.00
[REVISTA] Ciência Hoje                   | Edição: 47                  | R$ 15.50
[REVISTA] IEEE Spectrum                  | Edição: 312                 | R$ 28.00
[DVD]     2001: A Space Odyssey          | Duração: 141 min            | R$ 35.00
[DVD]     The Matrix                     | Duração: 136 min            | R$ 29.90

Valor total do acervo: R$ 318.30
```

## 5. Diferenças entre as implementações Java e Python

| Aspecto | Java | Python |
|---|---|---|
| **Interface Visitor** | Interface com métodos `visit` sobrecarregados para cada tipo. | Classe abstrata (`ABC`) com métodos de nomes distintos (`visit_livro`, etc.), pois Python não suporta sobrecarga. |
| **Interface Element** | Interface com `accept(Visitor)`. | Classe abstrata com `accept(visitor)`. |
| **Double dispatch** | Feito via sobrecarga de `visit`: `visitor.visit(this)` resolve o método pelo tipo estático de `this`. | Feito via nomes distintos: `visitor.visit_livro(self)` — o elemento escolhe explicitamente qual método chamar. |
| **Adição de novos elementos** | Exige adicionar um novo método `visit` em *todos* os visitantes existentes. | Idem: exige novo método `visit_X` em todos os visitantes. |
| **Adição de novas operações** | Cria-se um novo `ConcreteVisitor`; nenhum elemento é alterado. | Idem. |
| **Checagem de completude** | O compilador exige a implementação de todos os métodos da interface. | `@abstractmethod` garante a mesma segurança em tempo de instanciação. |

### Conclusão da comparação

A **ideia central do padrão é a mesma** nas duas linguagens: separar operações sobre objetos das classes desses objetos, usando o mecanismo de double dispatch para redirecionar a chamada ao método correto do visitante. A principal diferença está no tratamento da sobrecarga:

- Em **Java**, a sobrecarga de métodos resolve o double dispatch de forma transparente.
- Em **Python**, a ausência de sobrecarga exige que cada método do visitante tenha um nome único, e que o elemento chame explicitamente o método correspondente.

## 6. Vantagens do padrão

- **Aberto/Fechado**: elementos ficam fechados para modificação e abertos para extensão via novos visitantes.
- **Responsabilidade Única**: cada visitante encapsula uma única operação sobre toda a hierarquia de elementos.
- **Acumulação de estado**: um visitante pode acumular informações durante o percurso (como o total de preços).
- **Separação de concerns**: a lógica de operação fica fora das classes de domínio.

## 7. Desvantagem do padrão

- **Fragilidade na adição de novos elementos**: ao adicionar um novo tipo de elemento (ex: `EBook`), **todos** os visitantes existentes precisam ser atualizados com um novo método `visit`. Isso quebra o Princípio Aberto/Fechado em relação aos visitantes — que é o custo do mecanismo de double dispatch.

## 8. Aplicações reais

- **Compiladores**: percorrem a Árvore Sintática Abstrata (AST) com diferentes visitantes para análise semântica, geração de código e otimização.
- **Frameworks de serialização**: visitam objetos de domínio para exportar em JSON, XML ou CSV sem alterar as classes.
- **Ferramentas de análise estática**: percorrem estruturas de código com visitantes especializados em diferentes tipos de verificação.

## 9. Conclusão

O Visitor é ideal quando há uma hierarquia de classes **estável** e um conjunto de **operações variável** que precisa crescer com o tempo. Ele troca a flexibilidade na adição de operações pela rigidez na adição de novos tipos de elementos — uma troca deliberada que, quando bem aplicada, resulta em código modular, extensível e com responsabilidades bem definidas.
