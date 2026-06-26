package repository;

import model.Cliente;
import model.OrdemServico;
import model.StatusOrdemServico;
import model.Tecnico;
import util.FileUtil;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class OrdemServicoRepository {
    private static final String CAMINHO_ARQUIVO = "data/ordens.txt";
    private static final DateTimeFormatter FORMATO_DATA_ARQUIVO = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    private final ClienteRepository clienteRepository;
    private final TecnicoRepository tecnicoRepository;
    private final List<OrdemServico> ordens = new ArrayList<>();

    public OrdemServicoRepository(ClienteRepository clienteRepository, TecnicoRepository tecnicoRepository) {
        this.clienteRepository = clienteRepository;
        this.tecnicoRepository = tecnicoRepository;
        carregar();
    }

    public List<OrdemServico> listarTodos() {
        return new ArrayList<>(ordens);
    }

    public Optional<OrdemServico> buscarPorId(int id) {
        return ordens.stream()
                .filter(ordem -> ordem.getId() == id)
                .findFirst();
    }

    public int proximoId() {
        return ordens.stream()
                .mapToInt(OrdemServico::getId)
                .max()
                .orElse(0) + 1;
    }

    public void salvar(OrdemServico ordemServico) {
        for (int i = 0; i < ordens.size(); i++) {
            if (ordens.get(i).getId() == ordemServico.getId()) {
                ordens.set(i, ordemServico);
                salvarArquivo();
                return;
            }
        }

        ordens.add(ordemServico);
        salvarArquivo();
    }

    private void carregar() {
        ordens.clear();

        try {
            int numeroLinha = 0;

            for (String linha : FileUtil.lerLinhas(CAMINHO_ARQUIVO)) {
                numeroLinha++;

                if (linha.trim().isEmpty()) {
                    continue;
                }

                try {
                    List<String> campos = FileUtil.separarCampos(linha);

                    if (campos.size() < 6) {
                        System.out.println("Aviso: ordem de servico ignorada na linha " + numeroLinha + ".");
                        continue;
                    }

                    int id = Integer.parseInt(campos.get(0));
                    int clienteId = Integer.parseInt(campos.get(1));
                    int tecnicoId = Integer.parseInt(campos.get(2));

                    Optional<Cliente> cliente = clienteRepository.buscarPorId(clienteId);
                    Optional<Tecnico> tecnico = tecnicoRepository.buscarPorId(tecnicoId);

                    if (!cliente.isPresent() || !tecnico.isPresent()) {
                        System.out.println("Aviso: ordem de servico " + id + " ignorada por referencia invalida.");
                        continue;
                    }

                    OrdemServico ordemServico = new OrdemServico(
                            id,
                            cliente.get(),
                            tecnico.get(),
                            campos.get(3),
                            StatusOrdemServico.valueOf(campos.get(4)),
                            LocalDateTime.parse(campos.get(5), FORMATO_DATA_ARQUIVO)
                    );

                    ordens.add(ordemServico);
                } catch (RuntimeException erro) {
                    System.out.println("Aviso: ordem de servico invalida ignorada na linha " + numeroLinha + ".");
                }
            }
        } catch (IOException erro) {
            System.out.println("Nao foi possivel carregar ordens de servico: " + erro.getMessage());
        }
    }

    private void salvarArquivo() {
        List<String> linhas = new ArrayList<>();

        for (OrdemServico ordem : ordens) {
            linhas.add(FileUtil.juntarCampos(
                    String.valueOf(ordem.getId()),
                    String.valueOf(ordem.getCliente().getId()),
                    String.valueOf(ordem.getTecnico().getId()),
                    ordem.getDescricao(),
                    ordem.getStatus().name(),
                    ordem.getDataAbertura().format(FORMATO_DATA_ARQUIVO)
            ));
        }

        try {
            FileUtil.salvarLinhas(CAMINHO_ARQUIVO, linhas);
        } catch (IOException erro) {
            System.out.println("Nao foi possivel salvar ordens de servico: " + erro.getMessage());
        }
    }
}
