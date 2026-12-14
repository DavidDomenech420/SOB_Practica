/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package deim.urv.cat.homework2.model;

/**
 *
 * @author Kei
 */

import jakarta.enterprise.context.SessionScoped;
import jakarta.inject.Named;
import java.nio.charset.StandardCharsets;
import java.util.Base64;


@SessionScoped
@Named("userSession")
public class UserSession {
    String username;
    String authHeader;
    String returnUrl;
    
    public boolean isLoggedIn() {
        return username != null && !username.isEmpty();
    }
    
    public void login (String username, String password){
        if (username == null || password == null) {
            return;
        }
        this.username = username.trim();
        String raw = this.username + ":" + password;
        byte[] bytes = raw.getBytes(StandardCharsets.UTF_8);
        String encoded = Base64.getEncoder().encodeToString(bytes);
        this.authHeader = "Basic " + encoded;
    }
    
    public void logout(){
        username = null;
        authHeader = null;
        returnUrl = null;
    }

    public String getReturnUrl() {
        return returnUrl;
    }

    public void setReturnUrl(String string) {
        returnUrl = string;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getAuthHeader() {
        return authHeader;
    }

    public void setAuthHeader(String authHeader) {
        this.authHeader = authHeader;
    }
    
    
}
