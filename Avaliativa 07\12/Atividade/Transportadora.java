import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class Transportadora implements ImportacaoArquivos {
    private static final int TAMANHO = 1000;
    private static final Locale PT_BR = Locale.forLanguageTag("pt-BR");
    private static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private EncomendaNormal[] encomendasNormais = new EncomendaNormal[TAMANHO];
    private EncomendaExpressa[] encomendasExpressas = new EncomendaExpressa[TAMANHO];
    private int qtdNormais = 0;    // próxima posição livre (permite importar vários arquivos)
    private int qtdExpressas = 0;

    private String siglaNormal = "EN";
    private String siglaExpressa = "EE";
    private double precoKgNormal;
    private double precoKgExpressa;

    // Polimorfismo com interface: Transportadora assina o contrato ImportacaoArquivos
    @Override
    public void carregarConfiguracoes(String arqConfig) {
        try (BufferedReader br = new BufferedReader(new FileReader(arqConfig))) {
            br.readLine(); // cabeçalho
            String linha;
            int nroLinha = 1;
            while ((linha = br.readLine()) != null) {
                nroLinha++;
                if (linha.isBlank()) continue;
                try {
                    String[] c = linha.split(";", -1);
                    String tipo = c[0].trim();
                    String sigla = c[1].trim();
                    double preco = lerDecimal(c[2]);

                    if (tipo.equalsIgnoreCase("Normal")) {
                        siglaNormal = sigla;
                        precoKgNormal = preco;
                    } else if (tipo.equalsIgnoreCase("Expressa")) {
                        siglaExpressa = sigla;
                        precoKgExpressa = preco;
                    } else {
                        System.out.println("Config linha " + nroLinha + " ignorada (tipo desconhecido): " + linha);
                    }
                } catch (RuntimeException e) {
                    System.out.println("Config linha " + nroLinha + " ignorada (formato inválido): " + linha);
                }
            }
            System.out.printf(PT_BR, "Configuração carregada: Normal (%s) = R$ %.2f/kg | Expressa (%s) = R$ %.2f/kg%n",
                    siglaNormal, precoKgNormal, siglaExpressa, precoKgExpressa);
        } catch (IOException e) {
            System.out.println("Erro ao ler o arquivo de configuração: " + e.getMessage());
        }
    }

    @Override
    public void importarDados(String arqDadosEntrada) {
        int importadas = 0;
        int ignoradas = 0;

        try (BufferedReader br = new BufferedReader(new FileReader(arqDadosEntrada))) {
            br.readLine(); // cabeçalho
            String linha;
            int nroLinha = 1;
            while ((linha = br.readLine()) != null) {
                nroLinha++;
                if (linha.isBlank()) continue;
                try {
                    // Nro pedido;Data postagem;Tipo encomenda;Prazo Entrega;Peso;Fone Contato
                    String[] c = linha.split(";", -1);
                    int nroPedido = Integer.parseInt(c[0].trim());
                    LocalDate data = LocalDate.parse(c[1].trim(), FORMATO_DATA);
                    String tipo = c[2].trim();
                    double peso = lerDecimal(c[4]);

                    if (nroPedido <= 0 || peso <= 0) {
                        throw new IllegalArgumentException("valores inválidos");
                    }

                    if (tipo.equalsIgnoreCase(siglaNormal)) {
                        if (qtdNormais >= TAMANHO) {
                            System.out.println("Linha " + nroLinha + " ignorada: vetor de encomendas normais cheio.");
                            ignoradas++;
                            continue;
                        }
                        EncomendaNormal en = new EncomendaNormal();
                        en.setNroPedido(nroPedido);
                        en.setDataPostagem(data);
                        en.setPeso(peso);
                        encomendasNormais[qtdNormais++] = en;
                        importadas++;

                    } else if (tipo.equalsIgnoreCase(siglaExpressa)) {
                        if (qtdExpressas >= TAMANHO) {
                            System.out.println("Linha " + nroLinha + " ignorada: vetor de encomendas expressas cheio.");
                            ignoradas++;
                            continue;
                        }
                        int prazo = Integer.parseInt(c[3].trim());
                        if (prazo <= 0) {
                            throw new IllegalArgumentException("prazo inválido");
                        }
                        EncomendaExpressa ee = new EncomendaExpressa();
                        ee.setNroPedido(nroPedido);
                        ee.setDataPostagem(data);
                        ee.setPeso(peso);
                        ee.setPrazoEntrega(prazo);
                        ee.setFoneContato(c.length > 5 ? c[5].trim() : "");
                        encomendasExpressas[qtdExpressas++] = ee;
                        importadas++;

                    } else {
                        System.out.println("Linha " + nroLinha + " ignorada (tipo desconhecido '" + tipo + "').");
                        ignoradas++;
                    }
                } catch (RuntimeException e) {
                    System.out.println("Linha " + nroLinha + " ignorada (formato inválido): " + linha);
                    ignoradas++;
                }
            }
            System.out.println("Importação concluída: " + importadas + " encomenda(s) importada(s), "
                    + ignoradas + " linha(s) ignorada(s).");
        } catch (IOException e) {
            System.out.println("Erro ao ler o arquivo de dados: " + e.getMessage());
        }
    }

    public void exibirEncomendasNormais() {
        System.out.println("\n--- Encomendas Normais ---");
        if (qtdNormais == 0) {
            System.out.println("Nenhuma encomenda normal cadastrada.");
            return;
        }
        for (int i = 0; i < qtdNormais; i++) {
            exibirEncomenda(encomendasNormais[i], precoKgNormal);
        }
    }

    public void exibirEncomendasExpressas() {
        System.out.println("\n--- Encomendas Expressas ---");
        if (qtdExpressas == 0) {
            System.out.println("Nenhuma encomenda expressa cadastrada.");
            return;
        }
        for (int i = 0; i < qtdExpressas; i++) {
            exibirEncomenda(encomendasExpressas[i], precoKgExpressa);
        }
    }

    // Polimorfismo por herança (dynamic binding): o parâmetro é do tipo pai
    // (EncomendaNormal), mas em tempo de execução o Java chama o calcularFrete
    // do objeto real - o da normal ou o da expressa.
    private void exibirEncomenda(EncomendaNormal e, double precoKg) {
        System.out.printf(PT_BR, "Pedido: %d | Peso: %.2f kg | Frete: R$ %.2f%n",
                e.getNroPedido(), e.getPeso(), e.calcularFrete(precoKg));
    }

    private double lerDecimal(String texto) {
        return Double.parseDouble(texto.trim().replace(',', '.'));
    }
}
