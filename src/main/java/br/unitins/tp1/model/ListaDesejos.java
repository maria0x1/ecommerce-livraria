package br.unitins.tp1.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import jakarta.persistence.*;

@Entity
@Table(name="lista_desejos")
public class ListaDesejos extends DefaultEntity {
    @Column(name="data_criacao", nullable=false)
    private LocalDateTime dataCriacao;
    @OneToOne(fetch=FetchType.LAZY, optional=false)
    @JoinColumn(name="id_cliente", nullable=false, unique=true)
    private Cliente cliente;
    @OneToMany(mappedBy="listaDesejos", cascade=CascadeType.ALL, orphanRemoval=true)
    private List<ItemListaDesejos> itens = new ArrayList<>();

    public LocalDateTime getDataCriacao(){return dataCriacao;} public void setDataCriacao(LocalDateTime v){dataCriacao=v;}
    public Cliente getCliente(){return cliente;} public void setCliente(Cliente v){cliente=v;}
    public List<ItemListaDesejos> getItens(){return itens;}
    public void adicionar(ItemListaDesejos item){itens.add(item);item.setListaDesejos(this);}
    public void remover(ItemListaDesejos item){itens.remove(item);item.setListaDesejos(null);}
}
