/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package deim.urv.cat.homework2.service;

import deim.urv.cat.homework2.model.PromptModel;
import jakarta.ws.rs.client.Client;
import jakarta.ws.rs.client.ClientBuilder;
import jakarta.ws.rs.client.Invocation;
import jakarta.ws.rs.client.WebTarget;
import jakarta.ws.rs.core.GenericType;
import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Collections;
import java.util.List;

/**
 *
 * @author Kei
 */
public class PromptClientService {
    private static final String BASE_URI = "http://localhost:8080/Homework1/rest/api/v1";
    private Client client = ClientBuilder.newClient();
    
    public List<PromptModel> getPrompts(String author, String tag){
        WebTarget target = client.target(BASE_URI).path("prompt");
        if (author != null && !author.trim().isEmpty()){
            target.queryParam("author", author);
        }
        
        if (tag != null && !tag.trim().isEmpty()) {
            target.queryParam("tag", tag);
        }
        
        Response respuesta = target.request(MediaType.APPLICATION_JSON).get();
        
        if (respuesta.getStatus() == 200) {
            return respuesta.readEntity(new GenericType<List<PromptModel>>() {});
        }
        
        return Collections.emptyList();
    }
    
    public PromptModel getPromptById(Long id, String authHeader) throws UnauthorizedExceptions{
        WebTarget target = client.target(BASE_URI).path("prompt").path(String.valueOf(id));
        Invocation.Builder builder = target.request(MediaType.APPLICATION_JSON);
        if (authHeader != null && !authHeader.isEmpty()){
            builder.header(HttpHeaders.AUTHORIZATION, authHeader);
        }
        
        Response respuesta = builder.get();
        switch (respuesta.getStatus()){
            case 200: return respuesta.readEntity(PromptModel.class);
            case 401: throw new UnauthorizedExceptions("Prompt privado: Se requiere autenticación");
            default: return null;
        }
    }
    
    public boolean verifyCredentials(String username, String password) {
        if (username == null || username.trim().isEmpty() || password == null || password.isEmpty()){
            return false;
        }
        
        String raw = username.trim() + ":" + password;
        String authHeader = "Basic " + Base64.getEncoder().encodeToString(raw.getBytes(StandardCharsets.UTF_8));
        List<PromptModel> prompts = getPrompts(null, null);
        Long promptPrivateId = null;
        for (PromptModel prompt: prompts){
            if (prompt.isPrivate()){
                promptPrivateId = prompt.getId();
                break;
            }
        }
        
        if (promptPrivateId == null){
            return false;
        }
        
        WebTarget target = client.target(BASE_URI).path("prompt").path(String.valueOf(promptPrivateId));
        Invocation.Builder builder = target.request(MediaType.APPLICATION_JSON);
        if (authHeader != null && !authHeader.isEmpty()){
            builder.header(HttpHeaders.AUTHORIZATION, authHeader);
        }
        
        Response respuesta = builder.get();
        if (respuesta.getStatus() == 200){
            return true;
        }
        return false;
    }
}
