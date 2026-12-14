/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package deim.urv.cat.homework2.controller;

import deim.urv.cat.homework2.model.UserSession;
import deim.urv.cat.homework2.service.PromptClientService;
import jakarta.inject.Inject;
import jakarta.mvc.Controller;
import jakarta.mvc.Models;
import jakarta.ws.rs.FormParam;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;

/**
 *
 * @author Kei
 */

@Path("login")
@Controller
public class AuthController {
    @Inject private Models models;
    @Inject private UserSession userSession;
    @Inject private PromptClientService promptClientService;
    
    @GET
    public String showLoginForm(){
        if (userSession.isLoggedIn()){
            return "redirect:/prompts";
        }
        return "redirect:/login";
    }
    
    @POST
    public String processLogin(@FormParam("username") String username, @FormParam("password") String password){
        boolean valid = promptClientService.verifyCredentials(username, password);
        
        if (valid) {
            userSession.login(username, password);
            
            String targetUrl = userSession.getReturnUrl();
            if(targetUrl != null && !targetUrl.isEmpty()){
                userSession.setReturnUrl(null);
                return "redirect:" + targetUrl;
            }
            
            return "redirect:/prompts";
        }
        
        models.put("error", "Usuario o contraseña incorrectos");
        return "redirect:/login";
    }
    
    
    
}
