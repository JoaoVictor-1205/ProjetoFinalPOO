package view;

import model.Cliente;
import model.OrdemServico;
import model.StatusOrdemServico;
import model.Tecnico;
import service.ClienteService;
import service.OrdemServicoService;
import service.TecnicoService;

import java.util.List;
import java.util.Optional;
import java.util.Scanner;

public class Menu {
    private final Scanner scanner;
    private final ClienteService clienteService;
    private final TecnicoService tecnicoService;
    private final OrdemServicoService ordemServicoService;

    public Menu(
            ClienteService clienteService,
            TecnicoService tecnicoService,
            OrdemServicoService ordemServicoService
    ) {
        this.scanner = new Scanner(System.in);
        this.clienteService = clienteService;
        this.tecnicoService = tecnicoService;
        this.ordemServicoService = ordemServicoService;
    }

    public void exibir() {
        int opcao;

        do {
            exibirMenuPrincipal();
            opcao = lerInteiro("Escolha uma opcao: ");
            System.out.println();

            try {
                executarOpcao(opcao);
            } catch (IllegalArgumentException erro) {
                System.out.println("Erro: " + erro.getMessage());
            } catch (Exception erro) {
                System.out.println("Erro inesperado: " + erro.getMessage());
            }

            if (opcao != 0) {
                pausar();
            }
        } while (opcao != 0);
    }

    private void exibirMenuPrincipal() {
        System.out.println("\n====================================");
        System.out.println("  Gerenciador de Ordem de Servicos");
        System.out.println("====================================");
        System.out.println("1 - Cadastrar cliente");
        System.out.println("2 - Listar clientes");
        System.out.println("3 - Cadastrar tecnico");
        System.out.println("4 - Listar tecnicos");
        System.out.println("5 - Abrir ordem de servico");
        System.out.println("6 - Listar ordens de servico");
        System.out.println("7 - Buscar ordem de servico por ID");
        System.out.println("8 - Alterar status da ordem de servico");
        System.out.println("0 - Sair");
    }

    private void executarOpcao(int opcao) {
        switch (opcao) {
            case 1:
                cadastrarCliente();
                break;
            case 2:
                listarClientes();
                break;
            case 3:
                cadastrarTecnico();
                break;
            case 4:
                listarTecnicos();
                break;
            case 5:
                abrirOrdemServico();
                break;
            case 6:
                listarOrdensServico();
                break;
            case 7:
                buscarOrdemServicoPorId();
                break;
            case 8:
                alterarStatusOrdemServico();
                break;
            case 0:
                System.out.println("Sistema encerrado.");
                break;
            default:
                System.out.println("Opcao invalida.");
                break;
        }
    }

    private void cadastrarCliente() {
        System.out.println("=== Cadastro de cliente ===");
        String nome = lerTextoObrigatorio("Nome: ");
        String telefone = lerTextoObrigatorio("Telefone: ");
        String email = lerTextoObrigatorio("Email: ");

        Cliente cliente = clienteService.cadastrarCliente(nome, telefone, email);
        System.out.println("Cliente cadastrado com ID " + cliente.getId() + ".");
    }

    private void listarClientes() {
        System.out.println("=== Clientes cadastrados ===");
        List<Cliente> clientes = clienteService.listarClientes();

        if (clientes.isEmpty()) {
            System.out.println("Nenhum cliente cadastrado.");
            return;
        }

        for (Cliente cliente : clientes) {
            System.out.println(cliente);
        }
    }

    private void cadastrarTecnico() {
        System.out.println("=== Cadastro de tecnico ===");
        String nome = lerTextoObrigatorio("Nome: ");
        String especialidade = lerTextoObrigatorio("Especialidade: ");

        Tecnico tecnico = tecnicoService.cadastrarTecnico(nome, especialidade);
        System.out.println("Tecnico cadastrado com ID " + tecnico.getId() + ".");
    }

    private void listarTecnicos() {
        System.out.println("=== Tecnicos cadastrados ===");
        List<Tecnico> tecnicos = tecnicoService.listarTecnicos();

        if (tecnicos.isEmpty()) {
            System.out.println("Nenhum tecnico cadastrado.");
            return;
        }

        for (Tecnico tecnico : tecnicos) {
            System.out.println(tecnico);
        }
    }

    private void abrirOrdemServico() {
        System.out.println("=== Abertura de ordem de servico ===");

        List<Cliente> clientes = clienteService.listarClientes();
        List<Tecnico> tecnicos = tecnicoService.listarTecnicos();

        if (clientes.isEmpty()) {
            System.out.println("Cadastre pelo menos um cliente antes de abrir uma ordem.");
            return;
        }

        if (tecnicos.isEmpty()) {
            System.out.println("Cadastre pelo menos um tecnico antes de abrir uma ordem.");
            return;
        }

        System.out.println("\nClientes disponiveis:");
        for (Cliente cliente : clientes) {
            System.out.println(cliente);
        }

        int clienteId = lerInteiro("ID do cliente: ");

        System.out.println("\nTecnicos disponiveis:");
        for (Tecnico tecnico : tecnicos) {
            System.out.println(tecnico);
        }

        int tecnicoId = lerInteiro("ID do tecnico: ");
        String descricao = lerTextoObrigatorio("Descricao do problema: ");

        OrdemServico ordemServico = ordemServicoService.abrirOrdemServico(clienteId, tecnicoId, descricao);
        System.out.println("Ordem de servico aberta com ID " + ordemServico.getId() + ".");
    }

    private void listarOrdensServico() {
        System.out.println("=== Ordens de servico ===");
        List<OrdemServico> ordens = ordemServicoService.listarOrdensServico();

        if (ordens.isEmpty()) {
            System.out.println("Nenhuma ordem de servico cadastrada.");
            return;
        }

        for (OrdemServico ordem : ordens) {
            System.out.println(ordem);
        }
    }

    private void buscarOrdemServicoPorId() {
        System.out.println("=== Buscar ordem de servico ===");
        int id = lerInteiro("Digite o ID da ordem: ");
        Optional<OrdemServico> ordemServico = ordemServicoService.buscarOrdemServicoPorId(id);

        if (!ordemServico.isPresent()) {
            System.out.println("Ordem de servico nao encontrada.");
            return;
        }

        imprimirDetalhesOrdem(ordemServico.get());
    }

    private void alterarStatusOrdemServico() {
        System.out.println("=== Alterar status da ordem ===");

        if (ordemServicoService.listarOrdensServico().isEmpty()) {
            System.out.println("Nenhuma ordem de servico cadastrada.");
            return;
        }

        int id = lerInteiro("Digite o ID da ordem: ");
        Optional<OrdemServico> ordemAtual = ordemServicoService.buscarOrdemServicoPorId(id);

        if (!ordemAtual.isPresent()) {
            System.out.println("Ordem de servico nao encontrada.");
            return;
        }

        System.out.println("Status atual: " + ordemAtual.get().getStatus());
        StatusOrdemServico novoStatus = selecionarStatus();
        OrdemServico ordemAlterada = ordemServicoService.alterarStatus(id, novoStatus);

        System.out.println("Status alterado para " + ordemAlterada.getStatus() + ".");
    }

    private StatusOrdemServico selecionarStatus() {
        StatusOrdemServico[] statusDisponiveis = StatusOrdemServico.values();

        System.out.println("Status disponiveis:");
        for (int i = 0; i < statusDisponiveis.length; i++) {
            System.out.printf("%d - %s%n", i + 1, statusDisponiveis[i].getDescricao());
        }

        while (true) {
            int opcao = lerInteiro("Escolha o novo status: ");

            if (opcao >= 1 && opcao <= statusDisponiveis.length) {
                return statusDisponiveis[opcao - 1];
            }

            System.out.println("Status invalido.");
        }
    }

    private void imprimirDetalhesOrdem(OrdemServico ordem) {
        System.out.println("\nID: " + ordem.getId());
        System.out.println("Cliente: " + ordem.getCliente().getNome());
        System.out.println("Tecnico: " + ordem.getTecnico().getNome());
        System.out.println("Descricao: " + ordem.getDescricao());
        System.out.println("Status: " + ordem.getStatus());
        System.out.println("Data de abertura: " + ordem.getDataAberturaFormatada());
    }

    private int lerInteiro(String mensagem) {
        while (true) {
            System.out.print(mensagem);
            String entrada = scanner.nextLine().trim();

            try {
                return Integer.parseInt(entrada);
            } catch (NumberFormatException erro) {
                System.out.println("Digite um numero valido.");
            }
        }
    }

    private String lerTextoObrigatorio(String mensagem) {
        while (true) {
            System.out.print(mensagem);
            String entrada = scanner.nextLine().trim();

            if (!entrada.isEmpty()) {
                return entrada;
            }

            System.out.println("Este campo nao pode ficar vazio.");
        }
    }

    private void pausar() {
        System.out.print("\nPressione Enter para continuar...");
        scanner.nextLine();
    }
}
