/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package deim.urv.cat.homework2.model;

import java.util.Arrays;
import java.util.List;

/**
 *
 * @author Kei
 */
public class PromptModel {
    Long id;
    String title;
    String description;
    String template;
    boolean isPrivate;
    String Date;
    String author;
    List<String> tags;
    List<ToolSummary> tools;

    public PromptModel() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }
    
    public String getShortDescription() {
        if (this.description == null || this.description.trim().isEmpty()){
            return "";
        }
        
        String cleanDescription = this.description.trim();
        String[] words = cleanDescription.split("\\s");
        if (words.length <= 25){
            return cleanDescription;
        }
        
        return String.join(" ", Arrays.copyOfRange(words, 0, 25));
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getTemplate() {
        return template;
    }

    public void setTemplate(String template) {
        this.template = template;
    }

    public boolean isIsPrivate() {
        return isPrivate;
    }
    
    public boolean isPrivate() {
        return isPrivate;
    }

    public void setIsPrivate(boolean isPrivate) {
        this.isPrivate = isPrivate;
    }
    
    public void setPrivate(boolean isPrivate) {
        this.isPrivate = isPrivate;
    }

    public String getDate() {
        return Date;
    }

    public void setDate(String Date) {
        this.Date = Date;
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public List<String> getTags() {
        return tags;
    }

    public void setTags(List<String> tags) {
        this.tags = tags;
    }

    public List<ToolSummary> getTools() {
        return tools;
    }

    public void setTools(List<ToolSummary> tools) {
        this.tools = tools;
    }
    
    
}
