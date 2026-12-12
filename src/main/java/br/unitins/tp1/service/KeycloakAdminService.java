package br.unitins.tp1.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.eclipse.microprofile.config.inject.ConfigProperty;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;

@ApplicationScoped
public class KeycloakAdminService {
    private static final Duration CONNECT_TIMEOUT = Duration.ofSeconds(5);
    private static final Duration REQUEST_TIMEOUT = Duration.ofSeconds(10);
    private final String baseUrl, realm, clientId, clientSecret;
    private final HttpClient http;
    private final ObjectMapper json;
    private volatile String token;
    private volatile Instant tokenExpiry = Instant.EPOCH;

    @Inject
    public KeycloakAdminService(@ConfigProperty(name="keycloak.admin.url") String baseUrl,
            @ConfigProperty(name="keycloak.admin.realm") String realm,
            @ConfigProperty(name="keycloak.admin.client-id") String clientId,
            @ConfigProperty(name="keycloak.admin.client-secret") String clientSecret, ObjectMapper json) {
        this(baseUrl, realm, clientId, clientSecret, json,
                HttpClient.newBuilder().connectTimeout(CONNECT_TIMEOUT).build());
    }
    KeycloakAdminService(String baseUrl, String realm, String clientId, String clientSecret, ObjectMapper json, HttpClient http) {
        this.baseUrl=baseUrl.replaceAll("/$", ""); this.realm=realm; this.clientId=clientId; this.clientSecret=clientSecret; this.json=json; this.http=http;
    }
    public record NovoUsuario(String nome, String email, String senha) {
        public NovoUsuario { if(blank(nome)||blank(email)||blank(senha)) throw new IllegalArgumentException("Dados de usuário inválidos."); }
    }
    private static boolean blank(String v) { return v==null || v.isBlank(); }

    public synchronized String obterToken() {
        if (token != null && Instant.now().plusSeconds(20).isBefore(tokenExpiry)) return token;
        try {
            String body="grant_type=client_credentials&client_id="+form(clientId)+"&client_secret="+form(clientSecret);
            JsonNode result=send("POST", "/realms/"+segment(realm)+"/protocol/openid-connect/token", body, "application/x-www-form-urlencoded", null, 200);
            String value=result.path("access_token").asText();
            if(value.isBlank()) throw new KeycloakAdminException();
            token=value; tokenExpiry=Instant.now().plusSeconds(Math.max(1,result.path("expires_in").asLong(60)));
            return token;
        } catch (InterruptedException e) { Thread.currentThread().interrupt(); throw new KeycloakAdminException(); }
        catch (KeycloakAdminException e) { throw e; } catch(Exception e) { throw new KeycloakAdminException(); }
    }
    public String criarUsuario(NovoUsuario u) {
        if(u==null) throw new IllegalArgumentException("Dados de usuário inválidos.");
        try {
            String payload=json.writeValueAsString(Map.of("username",u.email(),"email",u.email(),"firstName",u.nome(),"enabled",true,"emailVerified",false,"credentials",List.of(Map.of("type","password","value",u.senha(),"temporary",false))));
            HttpResponse<String> response=adminRequest("POST","/admin/realms/"+segment(realm)+"/users",payload,"application/json",201);
            String location=response.headers().firstValue("Location").orElseThrow(KeycloakAdminException::new);
            URI uri=URI.create(location);
            URI configured=URI.create(baseUrl);
            if(!uri.isAbsolute() || uri.getHost()==null || !uri.getScheme().equalsIgnoreCase(configured.getScheme())
                    || !uri.getAuthority().equalsIgnoreCase(configured.getAuthority())) throw new KeycloakAdminException();
            String path=uri.getPath();
            String expected="/admin/realms/"+segment(realm)+"/users/";
            if(path==null || !path.startsWith(expected) || uri.getRawQuery()!=null || uri.getRawFragment()!=null) throw new KeycloakAdminException();
            String id=path.substring(expected.length());
            if(id.isBlank() || id.contains("/")) throw new KeycloakAdminException();
            return id;
        } catch(InterruptedException e){Thread.currentThread().interrupt();throw new KeycloakAdminException();}
        catch(KeycloakAdminException e){throw e;} catch(Exception e){throw new KeycloakAdminException();}
    }
    public void atribuirRoleCliente(String userId) {
        validarUserId(userId);
        try {
            String root="/admin/realms/"+segment(realm); JsonNode role=adminSend("GET",root+"/roles/CLIENTE",null,null,200);
            if(role.path("id").asText().isBlank() || !"CLIENTE".equals(role.path("name").asText())) throw new KeycloakAdminException();
            String payload=json.writeValueAsString(List.of(role));
            adminSend("POST",root+"/users/"+segment(userId)+"/role-mappings/realm",payload,"application/json",204);
        } catch(InterruptedException e){Thread.currentThread().interrupt();throw new KeycloakAdminException();}
        catch(KeycloakAdminException e){throw e;} catch(Exception e){throw new KeycloakAdminException();}
    }
    public void excluirUsuario(String userId) {
        validarUserId(userId);
        try { adminSend("DELETE","/admin/realms/"+segment(realm)+"/users/"+segment(userId),null,null,204); }
        catch(InterruptedException e){Thread.currentThread().interrupt();throw new KeycloakAdminException();}
        catch(KeycloakAdminException e){throw e;} catch(Exception e){throw new KeycloakAdminException();}
    }
    public void solicitarRedefinicaoSenha(String email) {
        try {
            JsonNode users=adminSend("GET","/admin/realms/"+segment(realm)+"/users?email="+form(email)+"&exact=true",null,null,200);
            if(!users.isArray() || users.isEmpty()) return;
            String id=users.get(0).path("id").asText(); if(blank(id)) return;
            adminSend("PUT","/admin/realms/"+segment(realm)+"/users/"+segment(id)+"/execute-actions-email",
                    json.writeValueAsString(List.of("UPDATE_PASSWORD")),"application/json",204);
        } catch(InterruptedException e){Thread.currentThread().interrupt();throw new KeycloakAdminException();}
        catch(KeycloakAdminException e){throw e;} catch(Exception e){throw new KeycloakAdminException();}
    }
    private static void validarUserId(String userId) { if(blank(userId)) throw new IllegalArgumentException("Identificador de usuário inválido."); }
    private JsonNode adminSend(String method,String path,String body,String type,int expected) throws Exception {
        HttpResponse<String> r=adminRequest(method,path,body,type,expected);
        return r.body()==null||r.body().isBlank()?json.createObjectNode():json.readTree(r.body());
    }
    private HttpResponse<String> adminRequest(String method,String path,String body,String type,int expected) throws Exception {
        String access=obterToken();
        HttpResponse<String> response=request(method,path,body,type,access);
        if(response.statusCode()==401) {
            synchronized(this) { if(access.equals(token)){token=null;tokenExpiry=Instant.EPOCH;} }
            access=obterToken(); response=request(method,path,body,type,access);
        }
        if(response.statusCode()!=expected) throw new KeycloakAdminException();
        return response;
    }
    private JsonNode send(String method,String path,String body,String type,String bearer,int expected) throws Exception {
        HttpResponse<String> r=request(method,path,body,type,bearer); if(r.statusCode()!=expected) throw new KeycloakAdminException();
        return r.body()==null||r.body().isBlank()?json.createObjectNode():json.readTree(r.body());
    }
    private HttpResponse<String> request(String method,String path,String body,String type,String bearer) throws IOException, InterruptedException {
        HttpRequest.Builder b=HttpRequest.newBuilder(URI.create(baseUrl+path)).timeout(REQUEST_TIMEOUT); if(type!=null)b.header("Content-Type",type); if(bearer!=null)b.header("Authorization","Bearer "+bearer);
        b.method(method,body==null?HttpRequest.BodyPublishers.noBody():HttpRequest.BodyPublishers.ofString(body)); return http.send(b.build(),HttpResponse.BodyHandlers.ofString());
    }
    private static String form(String s){return URLEncoder.encode(s,StandardCharsets.UTF_8);}
    private static String segment(String s){return URLEncoder.encode(s,StandardCharsets.UTF_8).replace("+","%20").replace("%21","!").replace("%27","'").replace("%28","(").replace("%29",")");}
    public static class KeycloakAdminException extends RuntimeException { public KeycloakAdminException(){super("Não foi possível concluir a operação de identidade.");} }
}
