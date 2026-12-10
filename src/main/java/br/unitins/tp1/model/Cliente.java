package br.unitins.tp1.model;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "cliente")
public class Cliente extends DefaultEntity {

    @NotBlank
    @Column(name = "keycloak_id", nullable = false, unique = true, length = 255)
    private String keycloakId;

    @NotBlank
    @Size(max = 120)
    @Column(nullable = false, length = 120)
    private String nome;

    @NotBlank
    @Size(min = 11, max = 11)
    @Column(nullable = false, unique = true, length = 11)
    private String cpf;

    @Size(max = 30)
    @Column(length = 30)
    private String telefone;

    @Column(nullable = false)
    private boolean ativo = true;

    @OneToMany(mappedBy = "cliente")
    private List<Endereco> enderecos = new ArrayList<>();

    public String getKeycloakId() { return keycloakId; }
    public void setKeycloakId(String keycloakId) { this.keycloakId = keycloakId; }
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
        if (endereco == null) {
            throw new IllegalArgumentException("O endereço é obrigatório.");
        }
        if (!enderecos.contains(endereco)) {
            enderecos.add(endereco);
        }
        if (endereco.getCliente() != this) {
            endereco.setCliente(this);
        }
    }

    public void removerEndereco(Endereco endereco) {
        enderecos.remove(endereco);
        if (endereco != null && endereco.getCliente() == this) {
            endereco.setCliente(null);
        }
    }
}
