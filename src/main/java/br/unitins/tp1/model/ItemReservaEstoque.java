package br.unitins.tp1.model;
import jakarta.persistence.*;
@Entity @Table(name="item_reserva_estoque",uniqueConstraints=@UniqueConstraint(name="uk_item_reserva_livro",columnNames={"id_reserva","id_livro_fisico"}))
public class ItemReservaEstoque extends DefaultEntity {
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="id_reserva",nullable=false) private ReservaEstoque reserva;
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="id_livro_fisico",nullable=false) private LivroFisico livro;
 @Column(nullable=false) private Integer quantidade;
 public ReservaEstoque getReserva(){return reserva;} public void setReserva(ReservaEstoque v){reserva=v;} public LivroFisico getLivro(){return livro;} public void setLivro(LivroFisico v){livro=v;} public Integer getQuantidade(){return quantidade;} public void setQuantidade(Integer v){quantidade=v;}
}
