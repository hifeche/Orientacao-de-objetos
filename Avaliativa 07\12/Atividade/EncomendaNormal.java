import java.time.LocalDate;

public class EncomendaNormal {
    private int nroPedido;
    private LocalDate dataPostagem;
    private double peso;

    public int getNroPedido() {
        return nroPedido;
    }

    public void setNroPedido(int nroPedido) {
        if (nroPedido > 0) {
            this.nroPedido = nroPedido;
        }
    }

    public LocalDate getDataPostagem() {
        return dataPostagem;
    }

    public void setDataPostagem(LocalDate dataPostagem) {
        this.dataPostagem = dataPostagem;
    }

    public double getPeso() {
        return peso;
    }

    public void setPeso(double peso) {
        if (peso > 0) {
            this.peso = peso;
        }
    }

    // Encomenda normal: peso x preço por kg.
    // Este método será sobrescrito (override) em EncomendaExpressa.
    public double calcularFrete(double precoKg) {
        return this.peso * precoKg;
    }
}
