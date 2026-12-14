/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package deim.urv.cat.homework2.controller;

import deim.urv.cat.homework2.model.PromptModel;
import deim.urv.cat.homework2.model.UserSession;
import deim.urv.cat.homework2.service.PromptClientService;
import deim.urv.cat.homework2.service.UnauthorizedExceptions;
import jakarta.inject.Inject;
import jakarta.mvc.Controller;
import jakarta.mvc.Models;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.QueryParam;
import java.util.List;

/**
 *
 * @author Kei
 */

@Path("prompts")
@Controller
public class PromptController {
    @Inject private Models models;
    @Inject private PromptClientService promptClientService;
    @Inject private UserSession userSession;
    
    @GET
    public String prompts(@QueryParam("author") String author, @QueryParam("tag") String tag){
        List<PromptModel> prompts = promptClientService.getPrompts(author, tag);
        
        models.put("prompts", prompts);
        models.put("selectedAuthor", author != null ? author : "");
        models.put("selectedTag", tag != null ? tag : "");
        
        return "redirect:/prompts";
    }
    
    @GET
    @Path("{id}")
    public String showPromptDetail(@PathParam("id") Long id) throws UnauthorizedExceptions{
        try{
            PromptModel prompt = promptClientService.getPromptById(id, userSession.getAuthHeader());
            if (prompt == null){
                models.put("errorMessage", "No se ha encontrado el prompt con el id " + id);
                return "redirect:/prompts";
            }
            models.put("prompt", prompt);
            return "redirect:/prompt-detail";
        } catch (UnauthorizedExceptions e) {
            userSession.setReturnUrl("/prompts/" + id);
            return "redirect:login";
        }
    }
}
