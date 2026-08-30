import java.util.Scanner;

public class Main {

    public static void main(String[] args) {

        Scanner input = new Scanner(System.in);

        ProdutorService produtorService = new ProdutorService();

        int opcao;

        do{

            System.out.println("\n===== CADASTRO DE PRODUTORES =====");
            System.out.println("1 - Cadastrar produtor");
            System.out.println("2 - Listar produtores");
            System.out.println("3 - Buscar produtor pelo CPF");
            System.out.println("4 - Editar produtor");
            System.out.println("5 - Excluir produtor");
            System.out.println("0 - Sair");
            System.out.println("Escolha uma opção");

            opcao = input.nextInt();
            input.nextLine();

            switch(opcao){

                case 1:
                    System.out.println("\n===== CADASTRAR PRODUTOR =====");

                    System.out.println("Nome: ");
                    String nome = input.nextLine();

                    System.out.println("CPF: ");
                    String cpf = input.nextLine();

                    System.out.println("Telefone: ");
                    String telefone = input.nextLine();

                    System.out.println("Cidade: ");
                    String cidade = input.nextLine();

                    System.out.println("Estado: ");
                    String estado = input.nextLine();

                    System.out.println("Nome da propriedade: ");
                    String nomeDaPropriedade = input.nextLine();

                    Produtor produtor = new Produtor(
                            nome,
                            cpf,
                            telefone,
                            cidade,
                            estado,
                            nomeDaPropriedade
                    );

                    produtorService.cadastrar(produtor);

                    System.out.println("Produto Cadastrado com sucesso!");
                    break;

                case 2:
                    produtorService.listar();
                    break;

                case 3:
                    System.out.println("\n===== BUSCAR PRODUTOR POR CPF =====");
                    System.out.println("CPF: ");
                    String cpfBusca = input.nextLine();
                    Produtor encontrado = produtorService.findByCpf(cpfBusca);
                    if (encontrado != null){
                        System.out.println("Produtor encontrado:");
                        System.out.println(encontrado);
                    } else {
                        System.out.println("Produtor não encontrado para o CPF informado.");
                    }
                    break;

                case 4:
                    System.out.println("\n===== EDITAR PRODUTOR =====");
                    System.out.println("CPF do produtor a editar: ");
                    String cpfEditar = input.nextLine();
                    Produtor p = produtorService.findByCpf(cpfEditar);
                    if (p == null){
                        System.out.println("Produtor não encontrado para o CPF informado.");
                        break;
                    }

                    System.out.println("Pressione Enter para manter o valor atual.");

                    System.out.println("Nome atual: " + p.getNome() + " | Novo: ");
                    String novoNome = input.nextLine();
                    if (novoNome.isEmpty()) novoNome = p.getNome();

                    System.out.println("CPF atual: " + p.getCpf() + " | Novo: ");
                    String novoCpf = input.nextLine();
                    if (novoCpf.isEmpty()) novoCpf = p.getCpf();

                    System.out.println("Telefone atual: " + p.getTelefone() + " | Novo: ");
                    String novoTelefone = input.nextLine();
                    if (novoTelefone.isEmpty()) novoTelefone = p.getTelefone();

                    System.out.println("Cidade atual: " + p.getCidade() + " | Novo: ");
                    String novaCidade = input.nextLine();
                    if (novaCidade.isEmpty()) novaCidade = p.getCidade();

                    System.out.println("Estado atual: " + p.getEstado() + " | Novo: ");
                    String novoEstado = input.nextLine();
                    if (novoEstado.isEmpty()) novoEstado = p.getEstado();

                    System.out.println("Nome da propriedade atual: " + p.getNomePropriedade() + " | Novo: ");
                    String novoNomePropriedade = input.nextLine();
                    if (novoNomePropriedade.isEmpty()) novoNomePropriedade = p.getNomePropriedade();

                    Produtor dadosAtualizados = new Produtor(
                            novoNome,
                            novoCpf,
                            novoTelefone,
                            novaCidade,
                            novoEstado,
                            novoNomePropriedade
                    );

                    boolean editou = produtorService.update(cpfEditar, dadosAtualizados);
                    if (editou){
                        System.out.println("Produtor atualizado com sucesso.");
                    } else {
                        System.out.println("Falha ao atualizar produtor.");
                    }

                    break;

                case 0:
                    System.out.println("Saindo do sistema...");
                    break;

                default:
                    System.out.println("Opção inválida!");
            }
        } while (opcao !=0);

        input.close();
    }
}