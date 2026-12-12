package br.unitins.tp1.service;

import br.unitins.tp1.dto.*;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;

@ApplicationScoped
public class CadastroClienteService {
 @Inject KeycloakAdminService keycloak;
 @Inject ClienteService clientes;
 @Inject EnderecoService enderecos;
 @Inject EntityManager entityManager;

 @Transactional public ClienteResponseDTO simples(CadastroSimplesDTO dto){
  String id=keycloak.criarUsuario(new KeycloakAdminService.NovoUsuario(dto.nome(),dto.email(),dto.senha()));
  try {keycloak.atribuirRoleCliente(id); ClienteResponseDTO result=dto.cpf()==null?clientes.createBasico(id,dto.nome()):clientes.create(id,new ClienteDTO(dto.nome(),dto.cpf(),null));entityManager.flush();return result;}
  catch(RuntimeException e){compensar(id);throw e;}
 }
 @Transactional public ClienteResponseDTO completo(CadastroCompletoDTO dto){
  String id=keycloak.criarUsuario(new KeycloakAdminService.NovoUsuario(dto.nome(),dto.email(),dto.senha()));
  try {
   keycloak.atribuirRoleCliente(id);
   ClienteResponseDTO result=clientes.create(id,new ClienteDTO(dto.nome(),dto.cpf(),dto.telefone()));
   for(EnderecoDTO endereco:dto.enderecos()==null?java.util.List.<EnderecoDTO>of():dto.enderecos()) enderecos.create(id,endereco);
   entityManager.flush(); return result;
  } catch(RuntimeException e){compensar(id);throw e;}
 }
 private void compensar(String id){try{keycloak.excluirUsuario(id);}catch(RuntimeException ignored){/* falha de compensação não deve revelar detalhes do Keycloak */}}
}
