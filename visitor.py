from __future__ import annotations
from abc import ABC, abstractmethod


# ─────────────────────────────────────────────
# Interfaces (classes abstratas)
# ─────────────────────────────────────────────

class Visitor(ABC):
    """Interface Visitor: declara um método visit para cada tipo de elemento."""

    @abstractmethod
    def visit_livro(self, livro: "Livro") -> None: ...

    @abstractmethod
    def visit_revista(self, revista: "Revista") -> None: ...

    @abstractmethod
    def visit_dvd(self, dvd: "DVD") -> None: ...


class ItemAcervo(ABC):
    """Interface Element: todo item do acervo deve aceitar um visitante."""

    @abstractmethod
    def accept(self, visitor: Visitor) -> None: ...


# ─────────────────────────────────────────────
# Elementos concretos
# ─────────────────────────────────────────────

class Livro(ItemAcervo):
    """Elemento concreto que representa um livro do acervo."""

    def __init__(self, titulo: str, autor: str, preco: float):
        self.titulo = titulo
        self.autor = autor
        self.preco = preco

    def accept(self, visitor: Visitor) -> None:
        visitor.visit_livro(self)

    def __repr__(self) -> str:
        return f"Livro: {self.titulo} ({self.autor})"


class Revista(ItemAcervo):
    """Elemento concreto que representa uma revista do acervo."""

    def __init__(self, nome: str, edicao: int, preco: float):
        self.nome = nome
        self.edicao = edicao
        self.preco = preco

    def accept(self, visitor: Visitor) -> None:
        visitor.visit_revista(self)

    def __repr__(self) -> str:
        return f"Revista: {self.nome} (Edição {self.edicao})"


class DVD(ItemAcervo):
    """Elemento concreto que representa um DVD do acervo."""

    def __init__(self, titulo: str, duracao_minutos: int, preco: float):
        self.titulo = titulo
        self.duracao_minutos = duracao_minutos
        self.preco = preco

    def accept(self, visitor: Visitor) -> None:
        visitor.visit_dvd(self)

    def __repr__(self) -> str:
        return f"DVD: {self.titulo} ({self.duracao_minutos} min)"


# ─────────────────────────────────────────────
# Visitantes concretos
# ─────────────────────────────────────────────

class CalculadorDePreco(Visitor):
    """
    Visitante concreto 1: percorre todos os itens e acumula
    o valor total do acervo sem modificar nenhum elemento.
    """

    def __init__(self):
        self._total = 0.0

    def visit_livro(self, livro: Livro) -> None:
        self._total += livro.preco

    def visit_revista(self, revista: Revista) -> None:
        self._total += revista.preco

    def visit_dvd(self, dvd: DVD) -> None:
        self._total += dvd.preco

    @property
    def total(self) -> float:
        return self._total


class RelatorioInventario(Visitor):
    """
    Visitante concreto 2: gera um relatório textual do inventário,
    formatando cada tipo de item de forma específica.
    """

    def __init__(self):
        self._linhas: list[str] = []

    def visit_livro(self, livro: Livro) -> None:
        self._linhas.append(
            f"[LIVRO]   {livro.titulo:<30} | Autor: {livro.autor:<20} | R$ {livro.preco:.2f}"
        )

    def visit_revista(self, revista: Revista) -> None:
        self._linhas.append(
            f"[REVISTA] {revista.nome:<30} | Edição: {revista.edicao:<19}| R$ {revista.preco:.2f}"
        )

    def visit_dvd(self, dvd: DVD) -> None:
        self._linhas.append(
            f"[DVD]     {dvd.titulo:<30} | Duração: {dvd.duracao_minutos} min"
            f"{'':<13}| R$ {dvd.preco:.2f}"
        )

    def get_relatorio(self) -> str:
        return "\n".join(self._linhas)


# ─────────────────────────────────────────────
# Código cliente
# ─────────────────────────────────────────────

if __name__ == "__main__":
    # Monta o acervo
    acervo: list[ItemAcervo] = [
        Livro("Clean Code",           "Robert C. Martin", 89.90),
        Livro("Design Patterns",      "GoF",              120.00),
        Revista("Ciência Hoje",       47,                 15.50),
        Revista("IEEE Spectrum",      312,                28.00),
        DVD("2001: A Space Odyssey",  141,                35.00),
        DVD("The Matrix",             136,                29.90),
    ]

    # Visitante 1: relatório de inventário
    relatorio = RelatorioInventario()
    for item in acervo:
        item.accept(relatorio)

    print("=== INVENTÁRIO DO ACERVO ===")
    print(relatorio.get_relatorio())

    # Visitante 2: cálculo de preço total
    calculador = CalculadorDePreco()
    for item in acervo:
        item.accept(calculador)

    print(f"\nValor total do acervo: R$ {calculador.total:.2f}")
