/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package service;

/**
 *
 * @author jamar
 */

import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.ws.rs.Path;
import model.entities.Tool;
import service.dto.ToolDTO;
import service.dto.ToolSummaryDTO;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import java.util.List;
import java.util.ArrayList;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.core.Response;

@Stateless
@Path("tool")

public class ToolFacadeREST extends AbstractFacade<Tool> {
    @PersistenceContext(unitName = "Homework1PU")
    private EntityManager em;
    
    public ToolFacadeREST() {
        super(Tool.class);
    }

    @Override
    protected EntityManager getEntityManager(){
        return em;
    }
    
    private ToolDTO convertirTool(Tool tool) {
        
        ToolDTO resultado = new ToolDTO();
        
        resultado.setId(tool.getId());
        resultado.setName(tool.getName());
        resultado.setDescription(tool.getDescription());
        resultado.setLanguage(tool.getLanguage());
        resultado.setCode(tool.getCode());
        resultado.setVersion(tool.getVersion());
        resultado.setCreationDate(tool.getCreationDate());
        
        if (tool.getAuthor() !=null) {
            resultado.setAuthorId(tool.getAuthor().getId());
            resultado.setAuthorUsername(tool.getAuthor().getUsername());
        }
        
        return resultado;
    }
    
    private ToolSummaryDTO convertirToolResumida(Tool tool){
        
        ToolSummaryDTO resultado = new ToolSummaryDTO();
        
        resultado.setId(tool.getId());
        resultado.setName(tool.getName());
        resultado.setLanguage(tool.getLanguage());
        
        if (tool.getAuthor() != null) {
            resultado.setAuthorUsername(tool.getAuthor().getUsername());
        }
        return resultado;
    }
    
    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public List<Object> obtenirTools (@QueryParam("author") String author, @QueryParam("language") String language) {
        List<Tool> eines = em.createQuery(
        "SELECT tool FROM Tool tool " +
        "WHERE (:author IS NULL OR tool.author.username = :author) " +
        "AND (:language IS NULL OR tool.language = :language) " +
        "ORDER BY tool.name",
        Tool.class).setParameter("author", author)
        .setParameter("language", language)
        .getResultList();
        
        List<Object> resultats = new ArrayList<>();

        for (Tool tool : eines) {
            if (tool.isIsPrivate()) {
                resultats.add(convertirToolResumida(tool));
            } else {
                resultats.add(convertirTool(tool));
            }
        }
        
        return resultats;
    }
    
    @GET
    @Path("{id}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response obtenirTool(@PathParam("id") Long id) {

        Tool tool = super.find(id);

        if (tool == null) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }

        if (tool.isIsPrivate()) {
            return Response.status(Response.Status.UNAUTHORIZED).build();
        }

       return Response.ok(convertirTool(tool)).build();
    }
}
