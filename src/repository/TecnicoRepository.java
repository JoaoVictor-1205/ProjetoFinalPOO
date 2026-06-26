package repository;

import model.Tecnico;
import util.FileUtil;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class TecnicoRepository {
    private static final String CAMINHO_ARQUIVO = "data/tecnicos.txt";

    private final List<Tecnico> tecnicos = new ArrayList<>();

    public TecnicoRepository() {
        carregar();
    }

    public List<Tecnico> listarTodos() {
        return new ArrayList<>(tecnicos);
    }

    public Optional<Tecnico> buscarPorId(int id) {
        return tecnicos.stream()
                .filter(tecnico -> tecnico.getId() == id)
                .findFirst();
    }

    public int proximoId() {
        return tecnicos.stream()
                .mapToInt(Tecnico::getId)
                .max()
                .orElse(0) + 1;
    }

    public void salvar(Tecnico tecnico) {
        for (int i = 0; i < tecnicos.size(); i++) {
            if (tecnicos.get(i).getId() == tecnico.getId()) {
                tecnicos.set(i, tecnico);
                salvarArquivo();
                return;
            }
        }

        tecnicos.add(tecnico);
        salvarArquivo();
    }

    private void carregar() {
        tecnicos.clear();

        try {
            int numeroLinha = 0;

            for (String linha : FileUtil.lerLinhas(CAMINHO_ARQUIVO)) {
                numeroLinha++;

                if (linha.trim().isEmpty()) {
                    continue;
                }

                try {
                    List<String> campos = FileUtil.separarCampos(linha);

                    if (campos.size() < 3) {
                        System.out.println("Aviso: tecnico ignorado na linha " + numeroLinha + ".");
                        continue;
                    }

                    Tecnico tecnico = new Tecnico(
                            Integer.parseInt(campos.get(0)),
                            campos.get(1),
                            campos.get(2)
                    );

                    tecnicos.add(tecnico);
                } catch (RuntimeException erro) {
                    System.out.println("Aviso: tecnico invalido ignorado na linha " + numeroLinha + ".");
                }
            }
        } catch (IOException erro) {
            System.out.println("Nao foi possivel carregar tecnicos: " + erro.getMessage());
        }
    }

    private void salvarArquivo() {
        List<String> linhas = new ArrayList<>();

        for (Tecnico tecnico : tecnicos) {
            linhas.add(FileUtil.juntarCampos(
                    String.valueOf(tecnico.getId()),
                    tecnico.getNome(),
                    tecnico.getEspecialidade()
            ));
        }

        try {
            FileUtil.salvarLinhas(CAMINHO_ARQUIVO, linhas);
        } catch (IOException erro) {
            System.out.println("Nao foi possivel salvar tecnicos: " + erro.getMessage());
        }
    }
}
