package repository;

import model.Cliente;
import util.FileUtil;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ClienteRepository {
    private static final String CAMINHO_ARQUIVO = "data/clientes.txt";

    private final List<Cliente> clientes = new ArrayList<>();

    public ClienteRepository() {
        carregar();
    }

    public List<Cliente> listarTodos() {
        return new ArrayList<>(clientes);
    }

    public Optional<Cliente> buscarPorId(int id) {
        return clientes.stream()
                .filter(cliente -> cliente.getId() == id)
                .findFirst();
    }

    public int proximoId() {
        return clientes.stream()
                .mapToInt(Cliente::getId)
                .max()
                .orElse(0) + 1;
    }

    public void salvar(Cliente cliente) {
        for (int i = 0; i < clientes.size(); i++) {
            if (clientes.get(i).getId() == cliente.getId()) {
                clientes.set(i, cliente);
                salvarArquivo();
                return;
            }
        }

        clientes.add(cliente);
        salvarArquivo();
    }

    private void carregar() {
        clientes.clear();

        try {
            int numeroLinha = 0;

            for (String linha : FileUtil.lerLinhas(CAMINHO_ARQUIVO)) {
                numeroLinha++;

                if (linha.trim().isEmpty()) {
                    continue;
                }

                try {
                    List<String> campos = FileUtil.separarCampos(linha);

                    if (campos.size() < 4) {
                        System.out.println("Aviso: cliente ignorado na linha " + numeroLinha + ".");
                        continue;
                    }

                    Cliente cliente = new Cliente(
                            Integer.parseInt(campos.get(0)),
                            campos.get(1),
                            campos.get(2),
                            campos.get(3)
                    );

                    clientes.add(cliente);
                } catch (RuntimeException erro) {
                    System.out.println("Aviso: cliente invalido ignorado na linha " + numeroLinha + ".");
                }
            }
        } catch (IOException erro) {
            System.out.println("Nao foi possivel carregar clientes: " + erro.getMessage());
        }
    }

    private void salvarArquivo() {
        List<String> linhas = new ArrayList<>();

        for (Cliente cliente : clientes) {
            linhas.add(FileUtil.juntarCampos(
                    String.valueOf(cliente.getId()),
                    cliente.getNome(),
                    cliente.getTelefone(),
                    cliente.getEmail()
            ));
        }

        try {
            FileUtil.salvarLinhas(CAMINHO_ARQUIVO, linhas);
        } catch (IOException erro) {
            System.out.println("Nao foi possivel salvar clientes: " + erro.getMessage());
        }
    }
}
