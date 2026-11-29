/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package service.dto;

/**
 *
 * @author jamar
 */
import java.util.Map;
import java.util.HashMap;
import jakarta.json.bind.annotation.JsonbProperty;
    
public class CustomerDTO {
    private Long id;
    private String username;
    private String email;
    private String fullName;
    private Map<String, Map<String, String>> links = new HashMap<>();

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }
    
    @JsonbProperty("_links")
    public Map<String, Map<String, String>> getLinks() {
        return links;
    }

    public void addLink(String nombre, String direccion) {
        Map<String, String> enlace = new HashMap<>();
        enlace.put("href", direccion);
        links.put(nombre, enlace);
    }

}
