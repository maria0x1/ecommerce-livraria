package br.unitins.tp1.resource;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.Test;
import br.unitins.tp1.dto.*;
import br.unitins.tp1.service.ContaService;
import br.unitins.tp1.service.RecuperacaoSenhaService;

class GestaoContaResourceTest {
    @Test void recoveryAlwaysReturnsGenericMessage() {
        RecuperacaoSenhaService recovery=mock(RecuperacaoSenhaService.class);
        CadastroClienteResource resource=new CadastroClienteResource(); resource.recuperacao=recovery;
        var response=resource.recuperar(new SolicitacaoRecuperacaoSenhaDTO("known@example.test"));
        assertEquals("Se a conta existir, você receberá instruções para redefinir a senha.",response.mensagem());
        verify(recovery).solicitar("known@example.test");
    }

    @Test void passwordChangeDelegatesToLocalAccountService() {
        ContaService conta=mock(ContaService.class);
        ClienteResource resource=new ClienteResource(); resource.contaService=conta;
        var dto=new AlterarSenhaDTO("senha-atual","senha-nova-segura");
        assertEquals(204,resource.alterarSenha(dto).getStatus());
        verify(conta).alterarSenha(dto);
    }
}
