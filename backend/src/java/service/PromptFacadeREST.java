/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package service;

import authn.Credentials;
import authn.Secured;
import com.sun.xml.messaging.saaj.util.Base64;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.StringTokenizer;
import model.entities.Customer;
import model.entities.Prompt;
import model.entities.Tool;
import service.dto.PromptCreateDTO;
import service.dto.PromptDetailDTO;
import service.dto.PromptSummaryDTO;
import service.dto.ToolDTO;

/**
 *
 * @author Kei
 */
@Stateless
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Path("prompt")
public class PromptFacadeREST extends AbstractFacade<Prompt>{
    @PersistenceContext(unitName = "Homework1PU") private EntityManager em;

    public PromptFacadeREST() {
        super(Prompt.class);
    }

    @Override
    protected EntityManager getEntityManager() {
        return em;
    }
    
    @GET
    public Response getPrompt(@QueryParam("author") String author, @QueryParam("tag") String tag){
        StringBuilder jpql = new StringBuilder("SELECT DISTINCT p FROM Prompt p WHERE 1=1");
        
        if( author != null && !author.trim().isEmpty()){
            jpql.append(" AND p.author.username = :author");
        }
        
        if( tag != null && !tag.trim().isEmpty()){
            jpql.append(" AND :tag MEMBER OF p.tags");
        }
        
        jpql.append(" ORDER BY p.title ASC");
        
        TypedQuery<Prompt> query = em.createQuery(jpql.toString(), Prompt.class);
        if( author != null && !author.trim().isEmpty()){
            query.setParameter("author", author);
        }
        
        if( tag != null && !tag.trim().isEmpty()){
            query.setParameter("tag", tag);
        }
        
        List<Prompt> resultQuery = query.getResultList();
        List<Object> result = new ArrayList<>();
        
        for (Prompt prompt: resultQuery){
            if (prompt.isIsPrivate()) {
                result.add(new PromptSummaryDTO(prompt));
            }
            else {
                result.add(new PromptDetailDTO(prompt));
            }
        }
        
        return Response.ok(result).build();
    }
    
    @GET
    @Path("{id}")
    public Response getPromptById(@PathParam("id") Long id, @Context HttpHeaders headers){
        Prompt p = super.find(id);
        String username;
        String password;
        if (p == null){
            return Response.status(Response.Status.NOT_FOUND).build();
        }
        
        if (p.isIsPrivate() && !isAuthorized(headers)){
            return Response.status(Response.Status.UNAUTHORIZED).build();
        } else {
            return Response.ok(new PromptDetailDTO(p)).build();
        }
    }

    @Secured
    @POST
    public Response createPrompt(PromptCreateDTO dto, @Context HttpHeaders headers){
        if(dto == null || dto.getAuthorId() == null || dto.getTitle() == null || dto.getTitle().trim().isEmpty() || dto.getTemplate() == null || dto.getTemplate().trim().isEmpty()){
            return Response.status(Response.Status.BAD_REQUEST).build();
        }
        Customer author = em.find(Customer.class, dto.getAuthorId());
        if (author == null) {
            return Response.status(Response.Status.BAD_REQUEST).build();
        }
        
        List<Tool> validTools = new ArrayList<Tool> ();
        if(dto.getToolsId() != null && !dto.getToolsId().isEmpty()){
            for (Long id: dto.getToolsId()){
                Tool t = em.find(Tool.class, id);
                if(t == null){
                    return Response.status(Response.Status.NOT_FOUND).build();
                }
                validTools.add(t);
            }
        }
        
        Prompt new_prompt = new Prompt();
        new_prompt.setTitle(dto.getTitle().trim());
        new_prompt.setDescription(dto.getDescription());
        new_prompt.setTemplate(dto.getTemplate().trim());
        new_prompt.setIsPrivate(dto.isIsPrivate());
        new_prompt.setCreationDate(new Date());
        if(dto.getTags() != null){
            new_prompt.setTags(new ArrayList<> (dto.getTags()));
        } else{
            new_prompt.setTags(new ArrayList<> ());
        }
        new_prompt.setAuthor(author);
        new_prompt.setTools(validTools);
        
        super.create(new_prompt);
        em.flush();
        
        return Response.status(Response.Status.CREATED).entity(Collections.singletonMap("id", new_prompt.getId())).build();
        
    }

    @GET
    @Path("{id}/tools")
    public Response getToolsFromPrompt(@PathParam("id") Long id, @Context HttpHeaders headers){
        Prompt p = super.find(id);
        
        if (p == null){
            return Response.status(Response.Status.NOT_FOUND).build();
        }
        
        if (p.isIsPrivate() && !isAuthorized(headers)){
            return Response.status(Response.Status.UNAUTHORIZED).build();
        }
        
        List<Tool> tools = p.getTools();
        if (tools == null || tools.isEmpty()){
            return Response.status(Response.Status.NOT_FOUND).build();
        }
        
        List<ToolDTO> toolDTOs = new ArrayList<>();
        for (Tool t: tools){
            toolDTOs.add(new ToolDTO(t));
        }
        return Response.ok(toolDTOs).build();
    }
    
    @Secured
    @PUT
    @Path("{id}/tools")
    public Response updateToolsFromPrompt(@PathParam("id") Long id, List<Long> toolIds){
        Prompt p = super.find(id);
        
        if (p == null){
            return Response.status(Response.Status.NOT_FOUND).build();
        }
        
        if (toolIds == null){
            return Response.status(Response.Status.BAD_REQUEST).build();
        }
        
        List<Tool> validTools = new ArrayList<Tool> ();
        for (Long tool_id: toolIds){
            Tool t = em.find(Tool.class, tool_id);
            if(t == null){
                return Response.status(Response.Status.NOT_FOUND).build();
            }
            validTools.add(t);
        }
        
        p.setTools(validTools);
        super.edit(p);
        return Response.ok(new PromptDetailDTO(p)).build();
    }
    
    @Secured
    @PUT
    @Path("{id}")
    public Response updatePrompt(@PathParam("id") Long id, PromptCreateDTO dto){
        Prompt p = super.find(id);
        
        if (p == null){
            return Response.status(Response.Status.NOT_FOUND).build();
        }
        
        if(dto == null || dto.getTitle() == null || dto.getTitle().trim().isEmpty() || dto.getTemplate() == null || dto.getTemplate().trim().isEmpty()){
            return Response.status(Response.Status.BAD_REQUEST).build();
        }
        
        p.setTitle(dto.getTitle());
        p.setDescription(dto.getDescription());
        p.setTemplate(dto.getTemplate());
        p.setIsPrivate(dto.isIsPrivate());
        p.setTags(new ArrayList<String>(dto.getTags()));
        
        super.edit(p);
        return Response.ok(new PromptDetailDTO(p)).build();
    }
    
    private boolean isAuthorized(HttpHeaders headers){
        String authHeader = headers.getHeaderString(HttpHeaders.AUTHORIZATION);
        if (authHeader == null || !authHeader.startsWith("Basic ")){
            return false;
        }
        String encoded = authHeader.substring("Basic ".length()).trim();
        String decode = new String(java.util.Base64.getDecoder().decode(encoded), StandardCharsets.UTF_8);
        String[] parts = decode.split(":", 2);
        if (parts.length != 2){
            return false;
        }
        String username = parts[0];
        String password = parts[1];
        TypedQuery<Credentials> query = em.createNamedQuery("Credentials.findUser", Credentials.class);
        Credentials c = query.setParameter("username", username)
            .getSingleResult();
        if(!c.getPassword().equals(password)) {
            return false;
        }
        return true;
    }
}
