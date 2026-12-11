/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package service.dto;

/**
 *
 * @author jamar
 */

import java.util.Date;
import model.entities.Tool;

public class ToolDTO {

    private Long id;
    private String name;
    private String description;
    private String language;
    private String code;
    private String version;
    private Date creationDate;
    private boolean isPrivate;
    private Long authorId;
    private String authorUsername;

    public ToolDTO(Tool t) {
        this.id = t.getId();
        this.name = t.getName();
        this.description = t.getDescription();
        this.language = t.getLanguage();
        this.code = t.getCode();
        this.version = t.getVersion();
        this.creationDate = t.getCreationDate();
        this.isPrivate = t.isIsPrivate();
        this.authorUsername = (t.getAuthor() != null) ? t.getAuthor().getUsername() : null;
        this.authorId = (t.getAuthor() != null) ? t.getAuthor().getId(): null;
    }

    public ToolDTO() {
    }

    
    
    public boolean isIsPrivate() {
        return isPrivate;
    }

    public void setIsPrivate(boolean isPrivate) {
        this.isPrivate = isPrivate;
    }


    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getLanguage() {
        return language;
    }

    public void setLanguage(String language) {
        this.language = language;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getVersion() {
        return version;
    }

    public void setVersion(String version) {
        this.version = version;
    }

    public Date getCreationDate() {
        return creationDate;
    }

    public void setCreationDate(Date creationDate) {
        this.creationDate = creationDate;
    }

    public Long getAuthorId() {
        return authorId;
    }

    public void setAuthorId(Long authorId) {
        this.authorId = authorId;
    }

    public String getAuthorUsername() {
        return authorUsername;
    }

    public void setAuthorUsername(String authorUsername) {
        this.authorUsername = authorUsername;
    }
    
}

