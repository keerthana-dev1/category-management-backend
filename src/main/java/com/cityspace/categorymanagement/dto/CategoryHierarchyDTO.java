package com.cityspace.categorymanagement.dto;

import java.util.ArrayList;
import java.util.List;

public class CategoryHierarchyDTO {

    private Long id;
    private String name;
    private String slug;
    private String status;

    private List<CategoryHierarchyDTO> subcategories = new ArrayList<>();

    public CategoryHierarchyDTO() {
    }

    public CategoryHierarchyDTO(Long id, String name, String slug, String status) {
        this.id = id;
        this.name = name;
        this.slug = slug;
        this.status = status;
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

    public String getSlug() {
        return slug;
    }

    public void setSlug(String slug) {
        this.slug = slug;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public List<CategoryHierarchyDTO> getSubcategories() {
        return subcategories;
    }

    public void setSubcategories(List<CategoryHierarchyDTO> subcategories) {
        this.subcategories = subcategories;
    }
}