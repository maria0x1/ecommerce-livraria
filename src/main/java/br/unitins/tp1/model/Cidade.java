package br.unitins.tp1.model;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "cidade")
public class Cidade extends DefaultEntity {

    @NotBlank
    @Size(max = 120)
    @Column(nullable = false, length = 120)
    private String nome;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_estado", nullable = false)
    private Estado estado;

    @OneToMany(mappedBy = "cidade")
    private List<Endereco> enderecos = new ArrayList<>();

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public Estado getEstado() { return estado; }
    public void setEstado(Estado estado) {
        Estado estadoAnterior = this.estado;
        this.estado = estado;
        if (estadoAnterior != null && estadoAnterior != estado) {
            estadoAnterior.getCidades().remove(this);
        }
        if (estado != null && !estado.getCidades().contains(this)) {
            estado.adicionarCidade(this);
        }
    }
    public List<Endereco> getEnderecos() { return enderecos; }

    public void adicionarEndereco(Endereco endereco) {
        if (endereco != null && !enderecos.contains(endereco)) {
            enderecos.add(endereco);
        }
        if (endereco != null && endereco.getCidade() != this) {
            endereco.setCidade(this);
        }
    }
}
