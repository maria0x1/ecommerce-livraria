package br.unitins.tp1.resource;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.api.Test;
import br.unitins.tp1.dto.SolicitacaoRecuperacaoSenhaDTO;
import br.unitins.tp1.model.Cliente;
import br.unitins.tp1.service.*;
import jakarta.ws.rs.ForbiddenException;
import jakarta.ws.rs.core.Response;

class GestaoContaResourceTest {
 @Test void recoveryAlwaysReturnsSameGenericMessageForExistingAndUnknownEmails(){
  KeycloakAdminService kc=mock(KeycloakAdminService.class);CadastroClienteResource r=new CadastroClienteResource();r.keycloak=kc;
  var first=r.recuperar(new SolicitacaoRecuperacaoSenhaDTO("known@example.test"));
  var second=r.recuperar(new SolicitacaoRecuperacaoSenhaDTO("unknown@example.test"));
  assertEquals(first,second);verify(kc).solicitarRedefinicaoSenha("known@example.test");verify(kc).solicitarRedefinicaoSenha("unknown@example.test");
 }
 @Test void recoveryCommunicationFailureStillReturnsGenericMessage(){KeycloakAdminService kc=mock(KeycloakAdminService.class);doThrow(new KeycloakAdminService.KeycloakAdminException()).when(kc).solicitarRedefinicaoSenha("x@example.test");CadastroClienteResource r=new CadastroClienteResource();r.keycloak=kc;assertEquals("Se a conta existir, você receberá instruções para redefinir a senha.",r.recuperar(new SolicitacaoRecuperacaoSenhaDTO("x@example.test")).mensagem());}
 @Test void passwordChangeRedirectUsesConfiguredKeycloakAccountConsole(){ClienteResource r=profileResource(true);Response response=r.alterarSenhaNoKeycloak();assertEquals(303,response.getStatus());assertEquals("https://id.example/realms/livraria/account/#/security/signingin",response.getLocation().toString());}
 @Test void inactiveClientCannotAccessPasswordChangeRedirect(){ClienteResource r=profileResource(false);assertThrows(ForbiddenException.class,r::alterarSenhaNoKeycloak);}
 private ClienteResource profileResource(boolean active){ClienteResource r=new ClienteResource();r.keycloakUrl="https://id.example";r.keycloakRealm="livraria";r.usuarioAutenticadoService=mock(UsuarioAutenticadoService.class);Cliente c=new Cliente();c.setAtivo(active);if(active)when(r.usuarioAutenticadoService.getClienteAutenticado()).thenReturn(c);else when(r.usuarioAutenticadoService.getClienteAutenticado()).thenThrow(new ForbiddenException("Conta inativa."));return r;}
}
