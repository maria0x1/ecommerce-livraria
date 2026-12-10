package br.unitins.tp1.model;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "estado")
public class Estado extends DefaultEntity {

    @NotBlank
    @Size(max = 100)
    @Column(nullable = false, length = 100)
    private String nome;

    @NotBlank
    @Pattern(regexp = "[A-Za-z]{2}")
    @Column(nullable = false, length = 2)
    private String sigla;

    @OneToMany(mappedBy = "estado")
    private List<Cidade> cidades = new ArrayList<>();

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public String getSigla() { return sigla; }
    public void setSigla(String sigla) { this.sigla = sigla == null ? null : sigla.toUpperCase(java.util.Locale.ROOT); }
    public List<Cidade> getCidades() { return cidades; }

    public void adicionarCidade(Cidade cidade) {
        if (cidade == null) {
            return;
        }
        if (cidade != null && !cidades.contains(cidade)) {
            cidades.add(cidade);
        }
        if (cidade.getEstado() != this) {
            cidade.setEstado(this);
        }
    }

    public void removerCidade(Cidade cidade) {
        cidades.remove(cidade);
    }
}
