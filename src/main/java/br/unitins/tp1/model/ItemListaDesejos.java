package br.unitins.tp1.model;

import java.time.LocalDateTime;
import jakarta.persistence.*;

@Entity
@Table(name="item_lista_desejos", uniqueConstraints=@UniqueConstraint(name="uk_item_lista_desejos_lista_livro", columnNames={"id_lista_desejos","id_livro"}))
public class ItemListaDesejos extends DefaultEntity {
    @Column(name="data_adicao",nullable=false) private LocalDateTime dataAdicao;
    @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="id_lista_desejos",nullable=false) private ListaDesejos listaDesejos;
    @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="id_livro",nullable=false) private Livro livro;
    public LocalDateTime getDataAdicao(){return dataAdicao;} public void setDataAdicao(LocalDateTime v){dataAdicao=v;}
    public ListaDesejos getListaDesejos(){return listaDesejos;} public void setListaDesejos(ListaDesejos v){listaDesejos=v;}
    public Livro getLivro(){return livro;} public void setLivro(Livro v){livro=v;}
}
