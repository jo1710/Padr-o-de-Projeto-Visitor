import java.util.ArrayList;
import java.util.List;

// Interface Visitor
interface Visitor {
    void visit(Livro livro);
    void visit(Revista revista);
    void visit(DVD dvd);
}

// Interface Element (elemento visitável)
interface ItemAcervo {
    void accept(Visitor visitor);
}

// Elemento concreto: Livro
class Livro implements ItemAcervo {
    private String titulo;
    private String autor;
    private double preco;

    public Livro(String titulo, String autor, double preco) {
        this.titulo = titulo;
        this.autor = autor;
        this.preco = preco;
    }

    public String getTitulo() { return titulo; }
    public String getAutor()  { return autor; }
    public double getPreco()  { return preco; }

    @Override
    public void accept(Visitor visitor) {
        visitor.visit(this);
    }

    @Override
    public String toString() {
        return "Livro: " + titulo + " (" + autor + ")";
    }
}

// Elemento concreto: Revista
class Revista implements ItemAcervo {
    private String nome;
    private int edicao;
    private double preco;

    public Revista(String nome, int edicao, double preco) {
        this.nome = nome;
        this.edicao = edicao;
        this.preco = preco;
    }

    public String getNome()   { return nome; }
    public int getEdicao()    { return edicao; }
    public double getPreco()  { return preco; }

    @Override
    public void accept(Visitor visitor) {
        visitor.visit(this);
    }

    @Override
    public String toString() {
        return "Revista: " + nome + " (Edição " + edicao + ")";
    }
}

// Elemento concreto: DVD
class DVD implements ItemAcervo {
    private String titulo;
    private int duracaoMinutos;
    private double preco;

    public DVD(String titulo, int duracaoMinutos, double preco) {
        this.titulo = titulo;
        this.duracaoMinutos = duracaoMinutos;
        this.preco = preco;
    }

    public String getTitulo()        { return titulo; }
    public int getDuracaoMinutos()   { return duracaoMinutos; }
    public double getPreco()         { return preco; }

    @Override
    public void accept(Visitor visitor) {
        visitor.visit(this);
    }

    @Override
    public String toString() {
        return "DVD: " + titulo + " (" + duracaoMinutos + " min)";
    }
}

// Visitante concreto 1: calcula o preço total do acervo
class CalculadorDePreco implements Visitor {
    private double total = 0;

    @Override
    public void visit(Livro livro) {
        total += livro.getPreco();
    }

    @Override
    public void visit(Revista revista) {
        total += revista.getPreco();
    }

    @Override
    public void visit(DVD dvd) {
        total += dvd.getPreco();
    }

    public double getTotal() {
        return total;
    }
}

// Visitante concreto 2: gera um relatório de inventário
class RelatorioInventario implements Visitor {
    private StringBuilder relatorio = new StringBuilder();

    @Override
    public void visit(Livro livro) {
        relatorio.append(String.format(
            "[LIVRO]   %-30s | Autor: %-20s | R$ %.2f%n",
            livro.getTitulo(), livro.getAutor(), livro.getPreco()
        ));
    }

    @Override
    public void visit(Revista revista) {
        relatorio.append(String.format(
            "[REVISTA] %-30s | Edição: %-18d | R$ %.2f%n",
            revista.getNome(), revista.getEdicao(), revista.getPreco()
        ));
    }

    @Override
    public void visit(DVD dvd) {
        relatorio.append(String.format(
            "[DVD]     %-30s | Duração: %d min%13s| R$ %.2f%n",
            dvd.getTitulo(), dvd.getDuracaoMinutos(), "", dvd.getPreco()
        ));
    }

    public String getRelatorio() {
        return relatorio.toString();
    }
}

// Classe principal (cliente)
public class Main {
    public static void main(String[] args) {
        // Monta o acervo
        List<ItemAcervo> acervo = new ArrayList<>();
        acervo.add(new Livro("Clean Code",            "Robert C. Martin", 89.90));
        acervo.add(new Livro("Design Patterns",       "GoF",              120.00));
        acervo.add(new Revista("Ciência Hoje",        47,                 15.50));
        acervo.add(new Revista("IEEE Spectrum",       312,                28.00));
        acervo.add(new DVD("2001: A Space Odyssey",   141,                35.00));
        acervo.add(new DVD("The Matrix",              136,                29.90));

        // Visitante 1: relatório de inventário
        RelatorioInventario relatorio = new RelatorioInventario();
        for (ItemAcervo item : acervo) {
            item.accept(relatorio);
        }
        System.out.println("=== INVENTÁRIO DO ACERVO ===");
        System.out.println(relatorio.getRelatorio());

        // Visitante 2: cálculo de preço total
        CalculadorDePreco calculador = new CalculadorDePreco();
        for (ItemAcervo item : acervo) {
            item.accept(calculador);
        }
        System.out.printf("Valor total do acervo: R$ %.2f%n", calculador.getTotal());
    }
}
