/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package service.dto;

/**
 *
 * @author jamar
 */
public class CustomerDTO {
    private Long id;
    private String username;
    private String email;
    private String fullName;
    private String latestTool;
    private String latestPrompt;
    
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public String getLatestTool() {
        return latestTool;
    }

    public void setLatestTool(String latestTool) {
        this.latestTool = latestTool;
    }

    public String getLatestPrompt() {
        return latestPrompt;
    }

    public void setLatestPrompt(String latestPrompt) {
        this.latestPrompt = latestPrompt;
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
}
