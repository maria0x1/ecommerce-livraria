package br.unitins.tp1.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import org.junit.jupiter.api.Test;

class ClienteEnderecoDomainTest {

    @Test
    void linksCustomerAddressCityAndStateInBothDirections() {
        Cliente cliente = new Cliente();
        Cidade cidade = new Cidade();
        Estado estado = new Estado();
        Endereco endereco = new Endereco();

        estado.adicionarCidade(cidade);
        cliente.adicionarEndereco(endereco);
        endereco.setCidade(cidade);

        assertSame(estado, cidade.getEstado());
        assertSame(cidade, endereco.getCidade());
        assertSame(cliente, endereco.getCliente());
        assertEquals(1, estado.getCidades().size());
        assertEquals(1, cidade.getEnderecos().size());
        assertEquals(1, cliente.getEnderecos().size());
    }
}
