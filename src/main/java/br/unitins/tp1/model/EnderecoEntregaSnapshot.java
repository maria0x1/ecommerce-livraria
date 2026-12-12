package br.unitins.tp1.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

@Embeddable
public class EnderecoEntregaSnapshot {
 @Column(name="entrega_cep",length=9) private String cep;
 @Column(name="entrega_logradouro",length=150) private String logradouro;
 @Column(name="entrega_numero",length=20) private String numero;
 @Column(name="entrega_complemento",length=100) private String complemento;
 @Column(name="entrega_bairro",length=100) private String bairro;
 @Column(name="entrega_tipo",length=16) private String tipo;
 @Column(name="entrega_cidade",length=120) private String cidade;
 @Column(name="entrega_estado",length=100) private String estado;
 @Column(name="entrega_sigla_estado",length=2) private String siglaEstado;
 protected EnderecoEntregaSnapshot(){}
 public static EnderecoEntregaSnapshot from(Endereco e){EnderecoEntregaSnapshot s=new EnderecoEntregaSnapshot();s.cep=e.getCep();s.logradouro=e.getLogradouro();s.numero=e.getNumero();s.complemento=e.getComplemento();s.bairro=e.getBairro();s.tipo=e.getTipo().name();s.cidade=e.getCidade().getNome();s.estado=e.getCidade().getEstado().getNome();s.siglaEstado=e.getCidade().getEstado().getSigla();return s;}
 public String getCep(){return cep;} public String getLogradouro(){return logradouro;} public String getNumero(){return numero;} public String getComplemento(){return complemento;} public String getBairro(){return bairro;} public String getTipo(){return tipo;} public String getCidade(){return cidade;} public String getEstado(){return estado;} public String getSiglaEstado(){return siglaEstado;}
}
