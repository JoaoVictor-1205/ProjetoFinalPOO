package model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class OrdemServico {
    private static final DateTimeFormatter FORMATO_EXIBICAO = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private int id;
    private Cliente cliente;
    private Tecnico tecnico;
    private String descricao;
    private StatusOrdemServico status;
    private LocalDateTime dataAbertura;

    public OrdemServico(
            int id,
            Cliente cliente,
            Tecnico tecnico,
            String descricao,
            StatusOrdemServico status,
            LocalDateTime dataAbertura
    ) {
        this.id = id;
        this.cliente = cliente;
        this.tecnico = tecnico;
        this.descricao = descricao;
        this.status = status;
        this.dataAbertura = dataAbertura;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        this.cliente = cliente;
    }

    public Tecnico getTecnico() {
        return tecnico;
    }

    public void setTecnico(Tecnico tecnico) {
        this.tecnico = tecnico;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public StatusOrdemServico getStatus() {
        return status;
    }

    public void setStatus(StatusOrdemServico status) {
        this.status = status;
    }

    public LocalDateTime getDataAbertura() {
        return dataAbertura;
    }

    public void setDataAbertura(LocalDateTime dataAbertura) {
        this.dataAbertura = dataAbertura;
    }

    public String getDataAberturaFormatada() {
        return dataAbertura.format(FORMATO_EXIBICAO);
    }

    @Override
    public String toString() {
        return String.format(
                "ID: %d | Cliente: %s | Tecnico: %s | Status: %s | Aberta em: %s | Descricao: %s",
                id,
                cliente.getNome(),
                tecnico.getNome(),
                status,
                getDataAberturaFormatada(),
                descricao
        );
    }
}
