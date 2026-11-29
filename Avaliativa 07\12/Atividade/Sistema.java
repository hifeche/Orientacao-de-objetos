import java.util.Scanner;

public class Sistema {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        Transportadora transportadora = new Transportadora();

        System.out.print("Nome do arquivo de configuração: ");
        transportadora.carregarConfiguracoes(sc.nextLine().trim());

        int opcao;
        do {
            System.out.println("\n===== MENU =====");
            System.out.println("1 - Importar arquivo de encomendas");
            System.out.println("2 - Exibir a lista de encomendas Normais");
            System.out.println("3 - Exibir a lista de encomendas Expressas");
            System.out.println("0 - Sair");
            System.out.print("Opção: ");

            try {
                opcao = Integer.parseInt(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                opcao = -1;
            }

            switch (opcao) {
                case 1:
                    System.out.print("Nome do arquivo de encomendas: ");
                    transportadora.importarDados(sc.nextLine().trim());
                    break;
                case 2:
                    transportadora.exibirEncomendasNormais();
                    break;
                case 3:
                    transportadora.exibirEncomendasExpressas();
                    break;
                case 0:
                    System.out.println("Encerrando.");
                    break;
                default:
                    System.out.println("Opção inválida.");
            }
        } while (opcao != 0);

        sc.close();
    }
}
