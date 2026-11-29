public interface ImportacaoArquivos {

    // A interface define O QUE deve ser feito (contrato).
    // A classe que implementa define COMO fazer.
    void carregarConfiguracoes(String arqConfig);

    void importarDados(String arqDadosEntrada);
}
