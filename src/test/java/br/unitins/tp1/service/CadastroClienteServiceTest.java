package br.unitins.tp1.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import br.unitins.tp1.dto.*;
import jakarta.persistence.EntityManager;
import jakarta.ws.rs.BadRequestException;

class CadastroClienteServiceTest {
 KeycloakAdminService keycloak; ClienteService clientes; EnderecoService enderecos; EntityManager em; CadastroClienteService service;
 @BeforeEach void setup(){keycloak=mock(KeycloakAdminService.class);clientes=mock(ClienteService.class);enderecos=mock(EnderecoService.class);em=mock(EntityManager.class);service=new CadastroClienteService();service.keycloak=keycloak;service.clientes=clientes;service.enderecos=enderecos;service.entityManager=em;when(keycloak.criarUsuario(any())).thenReturn("kc-id");}
 @Test void provisionsSimpleAccountWithoutCpf(){service.simples(new CadastroSimplesDTO("Ana","ana@example.test","fictitious-pass",null));verify(keycloak).atribuirRoleCliente("kc-id");verify(clientes).createBasico("kc-id","Ana");verify(em).flush();}
 @Test void simpleAccountCanIncludeCpf(){service.simples(new CadastroSimplesDTO("Ana","ana@example.test","fictitious-pass","52998224725"));verify(clientes).create("kc-id",new ClienteDTO("Ana","52998224725",null));}
 @Test void provisionsFullAccountAndAddresses(){var dto=new CadastroCompletoDTO("Ana","ana@example.test","fictitious-pass","52998224725","999",java.util.List.of());service.completo(dto);verify(clientes).create("kc-id",new ClienteDTO("Ana","52998224725","999"));verify(keycloak).atribuirRoleCliente("kc-id");}
 @Test void compensatesIdentityWhenLocalPersistenceFails(){doThrow(new BadRequestException("cpf duplicate")).when(clientes).createBasico("kc-id","Ana");assertThrows(BadRequestException.class,()->service.simples(new CadastroSimplesDTO("Ana","ana@example.test","fictitious-pass",null)));verify(keycloak).excluirUsuario("kc-id");}
 @Test void compensatesIdentityWhenRoleProvisioningFails(){doThrow(new KeycloakAdminService.KeycloakAdminException()).when(keycloak).atribuirRoleCliente("kc-id");assertThrows(KeycloakAdminService.KeycloakAdminException.class,()->service.simples(new CadastroSimplesDTO("Ana","ana@example.test","fictitious-pass",null)));verify(keycloak).excluirUsuario("kc-id");verifyNoInteractions(clientes);}
 @Test void failedIdentityDeletionDoesNotReplaceOriginalGenericError(){doThrow(new BadRequestException("local failure")).when(clientes).createBasico("kc-id","Ana");doThrow(new KeycloakAdminService.KeycloakAdminException()).when(keycloak).excluirUsuario("kc-id");var error=assertThrows(BadRequestException.class,()->service.simples(new CadastroSimplesDTO("Ana","ana@example.test","fictitious-pass",null)));assertEquals("local failure",error.getMessage());}
 @Test void identityCreationFailureDoesNotExposeCredentialOrAttemptCompensation(){doThrow(new KeycloakAdminService.KeycloakAdminException()).when(keycloak).criarUsuario(any());var error=assertThrows(KeycloakAdminService.KeycloakAdminException.class,()->service.simples(new CadastroSimplesDTO("Ana","ana@example.test","fictitious-pass",null)));assertFalse(error.getMessage().contains("fictitious-pass"));verify(keycloak,never()).excluirUsuario(anyString());}
}
