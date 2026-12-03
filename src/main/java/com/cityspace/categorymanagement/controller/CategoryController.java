package com.cityspace.categorymanagement.controller;

import com.cityspace.categorymanagement.dto.CategoryHierarchyDTO;
import com.cityspace.categorymanagement.dto.CategoryRequest;
import com.cityspace.categorymanagement.entity.Category;
import com.cityspace.categorymanagement.service.CategoryService;

import jakarta.validation.Valid;

import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/categories")
@CrossOrigin(origins = "*")
public class CategoryController {

    private final CategoryService service;

    public CategoryController(CategoryService service) {
        this.service = service;
    }

    // CREATE CATEGORY
    @PostMapping
    public Category create(@Valid @RequestBody CategoryRequest request) {
        return service.create(request);
    }

    // GET ALL CATEGORIES WITH SEARCH, FILTER, PAGINATION AND SORTING
    @GetMapping
    public Page<Category> getAll(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDirection) {

        return service.getFilteredCategories(
                search,
                status,
                page,
                size,
                sortBy,
                sortDirection
        );
    }

    // GET CATEGORY BY ID
    @GetMapping("/{id}")
    public Category getById(@PathVariable Long id) {
        return service.getById(id);
    }

    // UPDATE CATEGORY
    @PutMapping("/{id}")
    public Category update(
            @PathVariable Long id,
            @Valid @RequestBody CategoryRequest request) {

        return service.update(id, request);
    }

    // DELETE CATEGORY (SOFT DELETE)
    @DeleteMapping("/{id}")
    public String delete(@PathVariable Long id) {

        service.delete(id);

        return "Category deleted successfully";
    }

    // ACTIVATE / DEACTIVATE CATEGORY
    @PatchMapping("/{id}/status")
    public Category updateStatus(
            @PathVariable Long id,
            @RequestParam String status) {

        return service.updateStatus(id, status);
    }

    // CREATE SUBCATEGORY
    @PostMapping("/{id}/subcategories")
    public Category createSubcategory(
            @PathVariable Long id,
            @Valid @RequestBody CategoryRequest request) {

        request.setParentId(id);

        return service.create(request);
    }

    // GET SUBCATEGORIES
    @GetMapping("/{id}/subcategories")
    public List<Category> getSubcategories(@PathVariable Long id) {
        return service.getSubcategories(id);
    }

    // GET CATEGORY HIERARCHY
    @GetMapping("/hierarchy")
    public List<CategoryHierarchyDTO> getHierarchy() {
        return service.getHierarchy();
    }
}