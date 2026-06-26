import repository.ClienteRepository;
import repository.OrdemServicoRepository;
import repository.TecnicoRepository;
import service.ClienteService;
import service.OrdemServicoService;
import service.TecnicoService;
import view.Menu;

public class Main {
    public static void main(String[] args) {
        ClienteRepository clienteRepository = new ClienteRepository();
        TecnicoRepository tecnicoRepository = new TecnicoRepository();
        OrdemServicoRepository ordemServicoRepository = new OrdemServicoRepository(clienteRepository, tecnicoRepository);

        ClienteService clienteService = new ClienteService(clienteRepository);
        TecnicoService tecnicoService = new TecnicoService(tecnicoRepository);
        OrdemServicoService ordemServicoService = new OrdemServicoService(
                ordemServicoRepository,
                clienteService,
                tecnicoService
        );

        Menu menu = new Menu(clienteService, tecnicoService, ordemServicoService);
        menu.exibir();
    }
}
