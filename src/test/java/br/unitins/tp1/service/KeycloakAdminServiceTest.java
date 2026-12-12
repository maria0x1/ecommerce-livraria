package br.unitins.tp1.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.net.ConnectException;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpHeaders;
import java.io.ByteArrayOutputStream;
import java.nio.ByteBuffer;
import java.util.concurrent.Flow;
import java.lang.reflect.Field;
import java.time.Instant;
import java.time.Duration;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class KeycloakAdminServiceTest {
    private static final ObjectMapper JSON = new ObjectMapper();
    private final HttpClient http = mock(HttpClient.class);
    private final KeycloakAdminService service = new KeycloakAdminService("http://localhost:8180", "livraria", "admin-id", "secret-fake", JSON, http);

    @AfterEach void clearInterrupt() { Thread.interrupted(); }

    @SuppressWarnings("unchecked")
    private HttpResponse<String> response(int status, String body, String location) {
        HttpResponse<String> r=mock(HttpResponse.class); when(r.statusCode()).thenReturn(status); when(r.body()).thenReturn(body);
        when(r.headers()).thenReturn(java.net.http.HttpHeaders.of(location==null?java.util.Map.of():java.util.Map.of("Location",java.util.List.of(location)),(a,b)->true)); return r;
    }
    private void enqueue(HttpResponse<String> r) throws Exception { when(http.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class))).thenReturn(r); }
    private void enqueueSeq(HttpResponse<String>... rs) throws Exception {
        var seq=java.util.Arrays.asList(rs); AtomicInteger i=new AtomicInteger();
        when(http.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class))).thenAnswer(x->seq.get(i.getAndIncrement()));
    }
    private String body(HttpRequest request) throws Exception {
        var publisher=request.bodyPublisher().orElseThrow(); var out=new ByteArrayOutputStream();
        publisher.subscribe(new Flow.Subscriber<>() {
            public void onSubscribe(Flow.Subscription s){s.request(Long.MAX_VALUE);}
            public void onNext(ByteBuffer b){byte[] bytes=new byte[b.remaining()];b.get(bytes);out.writeBytes(bytes);}
            public void onError(Throwable t){throw new RuntimeException(t);} public void onComplete(){}
        }); return out.toString(java.nio.charset.StandardCharsets.UTF_8);
    }
    @Test void tokenObtainedAndCached() throws Exception {
        enqueue(response(200,"{\"access_token\":\"tok\",\"expires_in\":300}",null));
        assertEquals("tok",service.obterToken()); assertEquals("tok",service.obterToken()); verify(http,times(1)).send(any(HttpRequest.class),any(HttpResponse.BodyHandler.class));
    }
    @Test void unexpectedAndMissingTokenAreGeneric() throws Exception {
        enqueue(response(401,"secret fake",null)); var ex=assertThrows(KeycloakAdminService.KeycloakAdminException.class,service::obterToken); assertFalse(ex.getMessage().contains("secret"));
        reset(http); enqueue(response(200,"{}",null)); assertThrows(KeycloakAdminService.KeycloakAdminException.class,service::obterToken);
    }
    @Test void createsUserAndExtractsLocationId() throws Exception {
        enqueueSeq(response(200,"{\"access_token\":\"t\",\"expires_in\":300}",null),response(201,"", "http://localhost:8180/admin/realms/livraria/users/abc-123"));
        assertEquals("abc-123",service.criarUsuario(new KeycloakAdminService.NovoUsuario("Pessoa Fake","pessoa@example.test","senha-ficticia")));
        var captor=org.mockito.ArgumentCaptor.forClass(HttpRequest.class); verify(http,times(2)).send(captor.capture(),any(HttpResponse.BodyHandler.class));
        HttpRequest request=captor.getAllValues().get(1); JsonNode payload=JSON.readTree(body(request));
        assertEquals("pessoa@example.test",payload.path("username").asText()); assertEquals("pessoa@example.test",payload.path("email").asText());
        assertEquals("Pessoa Fake",payload.path("firstName").asText()); assertTrue(payload.path("enabled").asBoolean()); assertFalse(payload.path("emailVerified").asBoolean());
        assertEquals("password",payload.path("credentials").get(0).path("type").asText()); assertEquals("senha-ficticia",payload.path("credentials").get(0).path("value").asText()); assertFalse(payload.path("credentials").get(0).path("temporary").asBoolean());
    }
    @Test void missingOrInvalidLocationFailsWithoutSensitiveDetails() throws Exception {
        enqueueSeq(response(200,"{\"access_token\":\"tok-secret\",\"expires_in\":300}",null),response(201,"",null));
        var e=assertThrows(KeycloakAdminService.KeycloakAdminException.class,()->service.criarUsuario(new KeycloakAdminService.NovoUsuario("Pessoa","p@x.test","senha-secreta")));
        assertFalse(e.getMessage().contains("senha-secreta")); assertFalse(e.getMessage().contains("tok-secret"));
    }
    @Test void rejectsMalformedForeignRealmAndForeignServerLocations() throws Exception {
        for(String location:java.util.List.of("not a uri","http://other:8180/admin/realms/livraria/users/id","http://localhost:8180/admin/realms/other/users/id","http://localhost:8180/admin/realms/livraria/users/id/extra","http://localhost:8180/admin/realms/livraria/users/id?x=1")) {
            HttpClient client=mock(HttpClient.class); var sut=new KeycloakAdminService("http://localhost:8180","livraria","id","secret",JSON,client);
            when(client.send(any(HttpRequest.class),any(HttpResponse.BodyHandler.class))).thenAnswer(new org.mockito.stubbing.Answer<HttpResponse<String>>() {int n; public HttpResponse<String> answer(org.mockito.invocation.InvocationOnMock i){return response(n++==0?200:201,n==1?"{\"access_token\":\"t\",\"expires_in\":300}":"",n==2?location:null);}});
            assertThrows(KeycloakAdminService.KeycloakAdminException.class,()->sut.criarUsuario(new KeycloakAdminService.NovoUsuario("N","e@x.test","fake")));
        }
    }
    @Test void roleRequiresExactClientRoleAndId() throws Exception {
        for(String role:java.util.List.of("{\"name\":\"CLIENTE\"}","{\"id\":\"x\",\"name\":\"ADMIN\"}")) {
            reset(http);
            KeycloakAdminService freshService=new KeycloakAdminService("http://localhost:8180", "livraria", "admin-id", "secret-fake", JSON, http);
            enqueueSeq(response(200,"{\"access_token\":\"t\",\"expires_in\":300}",null),response(200,role,null));
            assertThrows(KeycloakAdminService.KeycloakAdminException.class,()->freshService.atribuirRoleCliente("u"));
            verify(http,times(2)).send(any(HttpRequest.class),any(HttpResponse.BodyHandler.class));
        }
    }
    @Test void rejectsEmptyUserIdsBeforeHttp() {
        assertThrows(IllegalArgumentException.class,()->service.atribuirRoleCliente(null)); assertThrows(IllegalArgumentException.class,()->service.atribuirRoleCliente(" "));
        assertThrows(IllegalArgumentException.class,()->service.excluirUsuario(null)); assertThrows(IllegalArgumentException.class,()->service.excluirUsuario(""));
        verifyNoInteractions(http);
    }
    @Test void expiredTokenIsFetchedAgainWithoutSleeping() throws Exception {
        enqueueSeq(response(200,"{\"access_token\":\"first\",\"expires_in\":300}",null),response(200,"{\"access_token\":\"second\",\"expires_in\":300}",null));
        assertEquals("first",service.obterToken()); Field expiry=KeycloakAdminService.class.getDeclaredField("tokenExpiry"); expiry.setAccessible(true); expiry.set(service,Instant.now().minusSeconds(1));
        assertEquals("second",service.obterToken()); verify(http,times(2)).send(any(HttpRequest.class),any(HttpResponse.BodyHandler.class));
    }
    @Test void assignsOnlyClienteAndDeletesUser() throws Exception {
        enqueueSeq(response(200,"{\"access_token\":\"t\",\"expires_in\":300}",null),response(200,"{\"id\":\"role-id\",\"name\":\"CLIENTE\"}",null),response(204,"",null),response(204,"",null));
        service.atribuirRoleCliente("user-1"); service.excluirUsuario("user-1");
        var captor=org.mockito.ArgumentCaptor.forClass(HttpRequest.class); verify(http,times(4)).send(captor.capture(),any(HttpResponse.BodyHandler.class));
        assertTrue(captor.getAllValues().get(1).uri().getPath().endsWith("/roles/CLIENTE"));
        assertEquals("DELETE",captor.getAllValues().get(3).method());
    }
    @Test void unauthorizedAdminRequestRenewsOnlyOnce() throws Exception {
        enqueueSeq(response(200,"{\"access_token\":\"old\",\"expires_in\":300}",null),response(401,"",null),response(200,"{\"access_token\":\"new\",\"expires_in\":300}",null),response(401,"",null));
        assertThrows(KeycloakAdminService.KeycloakAdminException.class,()->service.excluirUsuario("u"));
        var cap=org.mockito.ArgumentCaptor.forClass(HttpRequest.class); verify(http,times(4)).send(cap.capture(),any(HttpResponse.BodyHandler.class));
        assertEquals("Bearer old",cap.getAllValues().get(1).headers().firstValue("Authorization").orElseThrow());
        assertEquals("Bearer new",cap.getAllValues().get(3).headers().firstValue("Authorization").orElseThrow());
        assertEquals("DELETE",cap.getAllValues().get(1).method()); assertEquals("DELETE",cap.getAllValues().get(3).method());
    }
    @Test void interruptionsAreRestored() throws Exception {
        when(http.send(any(HttpRequest.class),any(HttpResponse.BodyHandler.class))).thenThrow(new InterruptedException());
        assertThrows(KeycloakAdminService.KeycloakAdminException.class,service::obterToken); assertTrue(Thread.currentThread().isInterrupted()); Thread.interrupted();
    }
    @Test void invalidDataDoesNotMakeHttpCalls() {
        assertThrows(IllegalArgumentException.class,()->new KeycloakAdminService.NovoUsuario(" ","x","y"));
        assertThrows(IllegalArgumentException.class,()->new KeycloakAdminService.NovoUsuario("N",null,"y"));
        assertThrows(IllegalArgumentException.class,()->new KeycloakAdminService.NovoUsuario("N","x","")); verifyNoInteractions(http);
    }
    @Test void communicationFailureDoesNotRetryCreate() throws Exception {
        AtomicInteger calls=new AtomicInteger(); when(http.send(any(HttpRequest.class),any(HttpResponse.BodyHandler.class))).thenAnswer(i->{if(calls.getAndIncrement()==0)return response(200,"{\"access_token\":\"t\",\"expires_in\":300}",null);throw new IOException();});
        assertThrows(KeycloakAdminService.KeycloakAdminException.class,()->service.criarUsuario(new KeycloakAdminService.NovoUsuario("Pessoa","p@x.test","fake")));
        verify(http,times(2)).send(any(HttpRequest.class),any(HttpResponse.BodyHandler.class));
    }
    @Test void setsRequestTimeout() throws Exception {
        enqueue(response(200,"{\"access_token\":\"t\",\"expires_in\":300}",null)); service.obterToken();
        var cap=org.mockito.ArgumentCaptor.forClass(HttpRequest.class); verify(http).send(cap.capture(),any(HttpResponse.BodyHandler.class)); assertEquals(Duration.ofSeconds(10),cap.getValue().timeout().orElseThrow());
    }
    @Test void passwordRecoverySendsUpdatePasswordActionForKnownEmail() throws Exception {
        HttpClient client=mock(HttpClient.class);var sut=new KeycloakAdminService("http://localhost:8180","livraria","admin","secret",JSON,client);
        when(client.send(any(HttpRequest.class),any(HttpResponse.BodyHandler.class))).thenAnswer(new org.mockito.stubbing.Answer<HttpResponse<String>>(){int n;public HttpResponse<String> answer(org.mockito.invocation.InvocationOnMock i){return switch(n++){case 0->response(200,"{\"access_token\":\"token\",\"expires_in\":300}",null);case 1->response(200,"[{\"id\":\"user-1\"}]",null);default->response(204,"",null);};}});
        sut.solicitarRedefinicaoSenha("known@example.test");var cap=org.mockito.ArgumentCaptor.forClass(HttpRequest.class);verify(client,times(3)).send(cap.capture(),any(HttpResponse.BodyHandler.class));
        assertEquals("PUT",cap.getAllValues().get(2).method());assertTrue(body(cap.getAllValues().get(2)).contains("UPDATE_PASSWORD"));
    }
    @Test void passwordRecoveryDoesNotSendActionForUnknownEmail() throws Exception {
        HttpClient client=mock(HttpClient.class);var sut=new KeycloakAdminService("http://localhost:8180","livraria","admin","secret",JSON,client);
        when(client.send(any(HttpRequest.class),any(HttpResponse.BodyHandler.class))).thenAnswer(new org.mockito.stubbing.Answer<HttpResponse<String>>(){int n;public HttpResponse<String> answer(org.mockito.invocation.InvocationOnMock i){return n++==0?response(200,"{\"access_token\":\"token\",\"expires_in\":300}",null):response(200,"[]",null);}});
        assertDoesNotThrow(()->sut.solicitarRedefinicaoSenha("unknown@example.test"));verify(client,times(2)).send(any(HttpRequest.class),any(HttpResponse.BodyHandler.class));
    }
    @Test void passwordRecoveryCommunicationFailureIsGeneric() throws Exception {
        HttpClient client=mock(HttpClient.class);var sut=new KeycloakAdminService("http://localhost:8180","livraria","admin","secret",JSON,client);
        when(client.send(any(HttpRequest.class),any(HttpResponse.BodyHandler.class))).thenAnswer(i->{if(i.getArgument(0, HttpRequest.class).uri().getPath().endsWith("/token"))return response(200,"{\"access_token\":\"sensitive-token\",\"expires_in\":300}",null);throw new IOException("secret body");});
        var error=assertThrows(KeycloakAdminService.KeycloakAdminException.class,()->sut.solicitarRedefinicaoSenha("known@example.test"));assertFalse(error.getMessage().contains("sensitive-token"));assertFalse(error.getMessage().contains("secret"));
    }
}
