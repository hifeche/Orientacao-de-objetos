public class EncomendaExpressa extends EncomendaNormal {
    private int prazoEntrega;
    private String foneContato;

    public int getPrazoEntrega() {
        return prazoEntrega;
    }

    public void setPrazoEntrega(int prazoEntrega) {
        if (prazoEntrega > 0) {
            this.prazoEntrega = prazoEntrega;
        }
    }

    public String getFoneContato() {
        return foneContato;
    }

    public void setFoneContato(String foneContato) {
        this.foneContato = foneContato;
    }

    // Polimorfismo de sobreposição (override): mesma assinatura da classe pai,
    // comportamento diferente.
    //  - prazo de 3 dias ou mais: peso x preço por kg
    //  - prazo de até 2 dias: peso x preço por kg + 25%
    @Override
    public double calcularFrete(double precoKg) {
        if (this.prazoEntrega >= 3) {
            return super.calcularFrete(precoKg);
        }
        return this.calcularFrete(precoKg, 0.25d);
    }

    // Polimorfismo por sobrecarga (overload): mesmo nome, parâmetros diferentes.
    // Calcula o frete com um percentual de acréscimo informado.
    public double calcularFrete(double precoKg, double percAcrescimo) {
        double valor = super.calcularFrete(precoKg);
        return valor + (valor * percAcrescimo);
    }
}
