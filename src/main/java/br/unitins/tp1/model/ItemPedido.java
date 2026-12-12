package br.unitins.tp1.model;
import java.math.BigDecimal;
import jakarta.persistence.*;
@Entity @Table(name="item_pedido")
public class ItemPedido extends DefaultEntity {
 @Column(nullable=false) private Integer quantidade;
 @Column(name="preco_unitario",nullable=false,precision=12,scale=2) private BigDecimal precoUnitario;
 @Column(nullable=false,precision=12,scale=2) private BigDecimal subtotal;
 @Column(name="titulo_livro",nullable=false,length=255) private String tituloLivro;
 @Column(name="isbn_livro",length=32) private String isbnLivro;
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="id_pedido",nullable=false) private Pedido pedido;
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="id_livro",nullable=false) private Livro livro;
 public Integer getQuantidade(){return quantidade;} public void setQuantidade(Integer v){quantidade=v;} public BigDecimal getPrecoUnitario(){return precoUnitario;} public void setPrecoUnitario(BigDecimal v){precoUnitario=v;} public BigDecimal getSubtotal(){return subtotal;} public void setSubtotal(BigDecimal v){subtotal=v;} public String getTituloLivro(){return tituloLivro;} public void setTituloLivro(String v){tituloLivro=v;} public String getIsbnLivro(){return isbnLivro;} public void setIsbnLivro(String v){isbnLivro=v;} public Pedido getPedido(){return pedido;} public void setPedido(Pedido v){pedido=v;} public Livro getLivro(){return livro;} public void setLivro(Livro v){livro=v;}
}
