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
import jakarta.ws.rs.core.Context;
import authn.Credentials;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.NoResultException;
import jakarta.ws.rs.core.HttpHeaders;
import java.nio.charset.StandardCharsets;
import authn.Secured;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Consumes;
import model.entities.Customer;
import service.dto.ToolCreateDTO;
import java.util.Date;
import java.util.Collections;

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
        StringBuilder jpql = new StringBuilder(
            "SELECT tool FROM Tool tool WHERE 1=1"
        );

        
        if (author != null && !author.trim().isEmpty()) {
            jpql.append(" AND tool.author.username = :author");
        }

        
        if (language != null && !language.trim().isEmpty()) {
            jpql.append(" AND tool.language = :language");
        }

        
        jpql.append(" ORDER BY tool.name ASC");

        TypedQuery<Tool> consulta = em.createQuery(
            jpql.toString(), Tool.class
        );

        if (author != null && !author.trim().isEmpty()) {
            consulta.setParameter("author", author);
        }

        if (language != null && !language.trim().isEmpty()) {
            consulta.setParameter("language", language);
        }

        List<Tool> eines = consulta.getResultList();
        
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
    public Response obtenirTool(@PathParam("id") Long id, @Context HttpHeaders headers) {

        Tool tool = super.find(id);

        if (tool == null) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }

        if (tool.isIsPrivate() && !isAuthorized(headers)) {
            return Response.status(Response.Status.UNAUTHORIZED).build();
        }

       return Response.ok(convertirTool(tool)).build();
    }
    
    private boolean isAuthorized(HttpHeaders headers) {

        String authHeader = headers.getHeaderString(
            HttpHeaders.AUTHORIZATION
        );

        if (authHeader == null || !authHeader.startsWith("Basic ")) {
            return false;
        }

        try {
            String encoded = authHeader.substring(6).trim();

            String decoded = new String(
                java.util.Base64.getDecoder().decode(encoded),
                StandardCharsets.UTF_8
            );

            String[] parts = decoded.split(":", 2);

            if (parts.length != 2) {
                return false;
            }

            String username = parts[0];
            String password = parts[1];

            TypedQuery<Credentials> consulta =
                em.createNamedQuery("Credentials.findUser", Credentials.class);

            Credentials credentials = consulta
                .setParameter("username", username)
                .getSingleResult();

            return credentials.getPassword().equals(password);

        } catch (IllegalArgumentException | NoResultException excepcio) {
            return false;
        }
    }
    
    @POST
    @Secured
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response crearTool(ToolCreateDTO dades) {
        if (dades == null || dades.getName() == null || dades.getName().trim().isEmpty() || dades.getCode() == null || dades.getCode().trim().isEmpty() || dades.getAuthorId() == null) {
            return Response.status(Response.Status.BAD_REQUEST).build();
        }
        
        Customer autor = em.find(Customer.class, dades.getAuthorId());

        if (autor == null) {
            return Response.status(Response.Status.BAD_REQUEST).build();
        }
        Tool eina = new Tool();

        eina.setName(dades.getName().trim());
        eina.setDescription(dades.getDescription());
        eina.setLanguage(dades.getLanguage());
        eina.setCode(dades.getCode());
        eina.setVersion(dades.getVersion());
        eina.setIsPrivate(dades.isIsPrivate());
        eina.setCreationDate(new Date());
        eina.setAuthor(autor);

        super.create(eina);
        em.flush();

        return Response.status(Response.Status.CREATED)
                .entity(Collections.singletonMap("id", eina.getId()))
                .build();
    }
    
    
}
    

