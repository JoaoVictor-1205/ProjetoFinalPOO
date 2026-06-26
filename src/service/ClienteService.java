package service;

import model.Cliente;
import repository.ClienteRepository;

import java.util.List;
import java.util.Optional;

public class ClienteService {
    private final ClienteRepository clienteRepository;

    public ClienteService(ClienteRepository clienteRepository) {
        this.clienteRepository = clienteRepository;
    }

    public Cliente cadastrarCliente(String nome, String telefone, String email) {
        validarCampoObrigatorio(nome, "Nome");
        validarCampoObrigatorio(telefone, "Telefone");
        validarCampoObrigatorio(email, "Email");

        if (!email.contains("@")) {
            throw new IllegalArgumentException("Email deve conter @.");
        }

        Cliente cliente = new Cliente(
                clienteRepository.proximoId(),
                nome.trim(),
                telefone.trim(),
                email.trim()
        );

        clienteRepository.salvar(cliente);
        return cliente;
    }

    public List<Cliente> listarClientes() {
        return clienteRepository.listarTodos();
    }

    public Optional<Cliente> buscarClientePorId(int id) {
        return clienteRepository.buscarPorId(id);
    }

    private void validarCampoObrigatorio(String valor, String nomeCampo) {
        if (valor == null || valor.trim().isEmpty()) {
            throw new IllegalArgumentException(nomeCampo + " nao pode ficar vazio.");
        }
    }
}
