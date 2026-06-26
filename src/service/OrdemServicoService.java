package service;

import model.Cliente;
import model.OrdemServico;
import model.StatusOrdemServico;
import model.Tecnico;
import repository.OrdemServicoRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public class OrdemServicoService {
    private final OrdemServicoRepository ordemServicoRepository;
    private final ClienteService clienteService;
    private final TecnicoService tecnicoService;

    public OrdemServicoService(
            OrdemServicoRepository ordemServicoRepository,
            ClienteService clienteService,
            TecnicoService tecnicoService
    ) {
        this.ordemServicoRepository = ordemServicoRepository;
        this.clienteService = clienteService;
        this.tecnicoService = tecnicoService;
    }

    public OrdemServico abrirOrdemServico(int clienteId, int tecnicoId, String descricao) {
        validarCampoObrigatorio(descricao, "Descricao");

        Cliente cliente = clienteService.buscarClientePorId(clienteId)
                .orElseThrow(() -> new IllegalArgumentException("Cliente nao encontrado."));

        Tecnico tecnico = tecnicoService.buscarTecnicoPorId(tecnicoId)
                .orElseThrow(() -> new IllegalArgumentException("Tecnico nao encontrado."));

        OrdemServico ordemServico = new OrdemServico(
                ordemServicoRepository.proximoId(),
                cliente,
                tecnico,
                descricao.trim(),
                StatusOrdemServico.ABERTA,
                LocalDateTime.now()
        );

        ordemServicoRepository.salvar(ordemServico);
        return ordemServico;
    }

    public List<OrdemServico> listarOrdensServico() {
        return ordemServicoRepository.listarTodos();
    }

    public Optional<OrdemServico> buscarOrdemServicoPorId(int id) {
        return ordemServicoRepository.buscarPorId(id);
    }

    public OrdemServico alterarStatus(int id, StatusOrdemServico novoStatus) {
        if (novoStatus == null) {
            throw new IllegalArgumentException("Status invalido.");
        }

        OrdemServico ordemServico = ordemServicoRepository.buscarPorId(id)
                .orElseThrow(() -> new IllegalArgumentException("Ordem de servico nao encontrada."));

        ordemServico.setStatus(novoStatus);
        ordemServicoRepository.salvar(ordemServico);
        return ordemServico;
    }

    private void validarCampoObrigatorio(String valor, String nomeCampo) {
        if (valor == null || valor.trim().isEmpty()) {
            throw new IllegalArgumentException(nomeCampo + " nao pode ficar vazia.");
        }
    }
}
