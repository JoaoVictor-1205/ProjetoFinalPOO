package service;

import model.Tecnico;
import repository.TecnicoRepository;

import java.util.List;
import java.util.Optional;

public class TecnicoService {
    private final TecnicoRepository tecnicoRepository;

    public TecnicoService(TecnicoRepository tecnicoRepository) {
        this.tecnicoRepository = tecnicoRepository;
    }

    public Tecnico cadastrarTecnico(String nome, String especialidade) {
        validarCampoObrigatorio(nome, "Nome");
        validarCampoObrigatorio(especialidade, "Especialidade");

        Tecnico tecnico = new Tecnico(
                tecnicoRepository.proximoId(),
                nome.trim(),
                especialidade.trim()
        );

        tecnicoRepository.salvar(tecnico);
        return tecnico;
    }

    public List<Tecnico> listarTecnicos() {
        return tecnicoRepository.listarTodos();
    }

    public Optional<Tecnico> buscarTecnicoPorId(int id) {
        return tecnicoRepository.buscarPorId(id);
    }

    private void validarCampoObrigatorio(String valor, String nomeCampo) {
        if (valor == null || valor.trim().isEmpty()) {
            throw new IllegalArgumentException(nomeCampo + " nao pode ficar vazio.");
        }
    }
}
