package br.unitins.tp1.model;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "cliente")
public class Cliente extends DefaultEntity {

    @OneToOne
    @JoinColumn(name = "id_usuario", unique = true)
    private Usuario usuario;

    @NotBlank
    @Size(max = 120)
    @Column(nullable = false, length = 120)
    private String nome;

    @Size(min = 11, max = 11)
    @Column(unique = true, length = 11)
    private String cpf;

    @Size(max = 30)
    @Column(length = 30)
    private String telefone;

    @Column(nullable = false)
    private boolean ativo = true;

    @OneToMany(mappedBy = "cliente")
    private List<Endereco> enderecos = new ArrayList<>();

    public Usuario getUsuario() { return usuario; }
    public void setUsuario(Usuario usuario) { this.usuario = usuario; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public String getCpf() { return cpf; }
    public void setCpf(String cpf) { this.cpf = CpfUtils.normalize(cpf); }
    public String getTelefone() { return telefone; }
    public void setTelefone(String telefone) { this.telefone = telefone; }
    public boolean isAtivo() { return ativo; }
    public void setAtivo(boolean ativo) { this.ativo = ativo; }
    public List<Endereco> getEnderecos() { return enderecos; }

    public void adicionarEndereco(Endereco endereco) {
        if (endereco == null) throw new IllegalArgumentException("O endereço é obrigatório.");
        if (!enderecos.contains(endereco)) enderecos.add(endereco);
        if (endereco.getCliente() != this) endereco.setCliente(this);
    }

    public void removerEndereco(Endereco endereco) {
        enderecos.remove(endereco);
        if (endereco != null && endereco.getCliente() == this) endereco.setCliente(null);
    }
}
