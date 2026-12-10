package br.unitins.tp1.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "endereco")
public class Endereco extends DefaultEntity {

    @NotBlank
    @Size(max = 9)
    @Column(nullable = false, length = 9)
    private String cep;

    @NotBlank
    @Size(max = 150)
    @Column(nullable = false, length = 150)
    private String logradouro;

    @NotBlank
    @Size(max = 20)
    @Column(nullable = false, length = 20)
    private String numero;

    @Size(max = 100)
    @Column(length = 100)
    private String complemento;

    @NotBlank
    @Size(max = 100)
    @Column(nullable = false, length = 100)
    private String bairro;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private TipoEndereco tipo;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_cliente", nullable = false)
    private Cliente cliente;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_cidade", nullable = false)
    private Cidade cidade;

    public String getCep() { return cep; }
    public void setCep(String cep) { this.cep = cep == null ? null : cep.replaceAll("\\D", ""); }
    public String getLogradouro() { return logradouro; }
    public void setLogradouro(String logradouro) { this.logradouro = logradouro; }
    public String getNumero() { return numero; }
    public void setNumero(String numero) { this.numero = numero; }
    public String getComplemento() { return complemento; }
    public void setComplemento(String complemento) { this.complemento = complemento; }
    public String getBairro() { return bairro; }
    public void setBairro(String bairro) { this.bairro = bairro; }
    public TipoEndereco getTipo() { return tipo; }
    public void setTipo(TipoEndereco tipo) { this.tipo = tipo; }
    public Cliente getCliente() { return cliente; }
    public void setCliente(Cliente cliente) {
        Cliente clienteAnterior = this.cliente;
        this.cliente = cliente;
        if (clienteAnterior != null && clienteAnterior != cliente) {
            clienteAnterior.getEnderecos().remove(this);
        }
        if (cliente != null && !cliente.getEnderecos().contains(this)) {
            cliente.adicionarEndereco(this);
        }
    }
    public Cidade getCidade() { return cidade; }

    public void setCidade(Cidade cidade) {
        Cidade cidadeAnterior = this.cidade;
        this.cidade = cidade;
        if (cidadeAnterior != null && cidadeAnterior != cidade) {
            cidadeAnterior.getEnderecos().remove(this);
        }
        if (cidade != null) {
            cidade.adicionarEndereco(this);
        }
    }
}
