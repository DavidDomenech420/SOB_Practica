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
import model.entities.Customer;
import service.dto.CustomerDTO;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import java.util.List;
import java.util.ArrayList;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.core.Response;
import java.util.List;
import model.entities.Tool;
import model.entities.Prompt;

@Stateless
@Path("customer")
public class CustomerFacadeREST extends AbstractFacade<Customer> {
    
    @PersistenceContext(unitName = "Homework1PU")
    private EntityManager em;

    public CustomerFacadeREST() {
        super(Customer.class);
    }

    @Override
    protected EntityManager getEntityManager() {
        return em;
    }
    
    private CustomerDTO convertirCustomer(Customer customer) {

        CustomerDTO resultado = new CustomerDTO();

        resultado.setId(customer.getId());
        resultado.setUsername(customer.getUsername());
        resultado.setEmail(customer.getEmail());
        resultado.setFullName(customer.getFullName());

        
        List<Tool> eines = em.createQuery(
            "SELECT tool FROM Tool tool " +
            "WHERE tool.author.id = :customerId " +
            "ORDER BY tool.creationDate DESC, tool.id DESC",
            Tool.class
        )
        .setParameter("customerId", customer.getId())
        .setMaxResults(1)
        .getResultList();

        if (!eines.isEmpty()) {
            Tool ultimaEina = eines.get(0);

            resultado.addLink(
                "last-tool-added",
                "/SOB_Practica/rest/api/v1/tool/" + ultimaEina.getId()
            );
        }
        
        
        List<Prompt> prompts = em.createQuery(
            "SELECT prompt FROM Prompt prompt " +
            "WHERE prompt.author.id = :customerId " +
            "ORDER BY prompt.creationDate DESC, prompt.id DESC",
            Prompt.class
        )
        .setParameter("customerId", customer.getId())
        .setMaxResults(1)
        .getResultList();

        if (!prompts.isEmpty()) {
           Prompt ultimoPrompt = prompts.get(0);

            resultado.addLink(
          "last-prompt-added",
                "/SOB_Practica/rest/api/v1/prompt/" + ultimoPrompt.getId()
            );
        }

        
        return resultado;
    }
    
    
    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public List<CustomerDTO> obtenirCustomers() {

        List<Customer> clients = super.findAll();
        
        List<CustomerDTO> resultats = new ArrayList<>();
    
        for (Customer customer : clients) {
            resultats.add(convertirCustomer(customer));
        }

       return resultats;
    }

    
    @GET
    @Path("{id}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response obtenirCustomer(@PathParam("id") Long id) {

        Customer customer = super.find(id);

        if (customer == null) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }

        return Response.ok(convertirCustomer(customer)).build();
    }

}
