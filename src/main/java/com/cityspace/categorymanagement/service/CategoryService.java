package com.cityspace.categorymanagement.service;

import com.cityspace.categorymanagement.dto.CategoryHierarchyDTO;
import com.cityspace.categorymanagement.dto.CategoryRequest;
import com.cityspace.categorymanagement.entity.Category;
import com.cityspace.categorymanagement.repository.CategoryRepository;

import jakarta.persistence.EntityNotFoundException;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
public class CategoryService {

    private final CategoryRepository repository;

    public CategoryService(CategoryRepository repository) {
        this.repository = repository;
    }

    // CREATE CATEGORY
    public Category create(CategoryRequest request) {

        validateName(request.getName());

        Category category = new Category();

        category.setCategoryCode(
                "CAT-" + UUID.randomUUID().toString().substring(0, 8)
        );

        category.setName(request.getName().trim());
        category.setSlug(generateUniqueSlug(request.getName()));
        category.setDescription(request.getDescription());
        category.setIcon(request.getIcon());

        category.setDisplayOrder(
                request.getDisplayOrder() != null
                        ? request.getDisplayOrder()
                        : 0
        );

        if (request.getParentId() != null) {
            Category parent = getById(request.getParentId());
            category.setParent(parent);
        }

        return repository.save(category);
    }

    // GET ALL CATEGORIES
    public List<Category> getAll() {
        return repository.findByDeletedAtIsNull();
    }

    // GET CATEGORY BY ID
    public Category getById(Long id) {

        Category category = repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Category not found with ID: " + id
                ));

        if (category.getDeletedAt() != null) {
            throw new EntityNotFoundException(
                    "Category has been deleted"
            );
        }

        return category;
    }

    // UPDATE CATEGORY
    public Category update(Long id, CategoryRequest request) {

        validateName(request.getName());

        Category category = getById(id);

        String newName = request.getName().trim();

        // Generate new slug only when name changes
        if (!category.getName().equalsIgnoreCase(newName)) {
            category.setSlug(generateUniqueSlug(newName));
        }

        category.setName(newName);
        category.setDescription(request.getDescription());
        category.setIcon(request.getIcon());

        if (request.getDisplayOrder() != null) {
            category.setDisplayOrder(request.getDisplayOrder());
        }

        // UPDATE PARENT CATEGORY
        if (request.getParentId() != null) {

            if (request.getParentId().equals(id)) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Category cannot be its own parent"
                );
            }

            Category parent = getById(request.getParentId());
            category.setParent(parent);

        } else {
            category.setParent(null);
        }

        return repository.save(category);
    }

    // SOFT DELETE CATEGORY
    public void delete(Long id) {

        Category category = getById(id);

        category.setStatus("INACTIVE");
        category.setDeletedAt(LocalDateTime.now());

        repository.save(category);
    }

    // ACTIVATE / DEACTIVATE CATEGORY
    public Category updateStatus(Long id, String status) {

        Category category = getById(id);

        if (status == null ||
                (!status.equalsIgnoreCase("ACTIVE")
                        && !status.equalsIgnoreCase("INACTIVE"))) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Status must be ACTIVE or INACTIVE"
            );
        }

        category.setStatus(status.toUpperCase());

        return repository.save(category);
    }

    // GET SUBCATEGORIES
    public List<Category> getSubcategories(Long parentId) {

        getById(parentId);

        return repository.findByParent_IdAndDeletedAtIsNull(parentId);
    }

    // GET CATEGORY HIERARCHY
    public List<CategoryHierarchyDTO> getHierarchy() {

        List<Category> categories = repository.findByDeletedAtIsNull();

        return categories.stream()
                .filter(category ->
                        "ACTIVE".equalsIgnoreCase(category.getStatus()))
                .filter(category -> category.getParentId() == null)
                .map(this::buildHierarchy)
                .toList();
    }

    // BUILD PARENT-CHILD HIERARCHY
    private CategoryHierarchyDTO buildHierarchy(Category category) {

        CategoryHierarchyDTO dto = new CategoryHierarchyDTO(
                category.getId(),
                category.getName(),
                category.getSlug(),
                category.getStatus()
        );

        List<CategoryHierarchyDTO> children = repository
                .findByParent_IdAndDeletedAtIsNull(category.getId())
                .stream()
                .filter(child ->
                        "ACTIVE".equalsIgnoreCase(child.getStatus()))
                .map(this::buildHierarchy)
                .toList();

        dto.setSubcategories(children);

        return dto;
    }

    // SEARCH CATEGORY
    public List<Category> search(String keyword) {

        if (keyword == null || keyword.isBlank()) {
            return getAll();
        }

        String normalizedKeyword = keyword.toLowerCase().trim();

        return repository.findByDeletedAtIsNull()
                .stream()
                .filter(category ->
                        category.getName()
                                .toLowerCase()
                                .contains(normalizedKeyword)
                                ||
                                category.getSlug()
                                        .toLowerCase()
                                        .contains(normalizedKeyword))
                .toList();
    }

    // PAGINATION, SEARCH, STATUS FILTER AND SORTING
    public Page<Category> getFilteredCategories(
            String search,
            String status,
            int page,
            int size,
            String sortBy,
            String sortDirection) {

        // Validate page number
        if (page < 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Page number cannot be negative"
            );
        }

        // Validate page size
        if (size < 1 || size > 100) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Page size must be between 1 and 100"
            );
        }

        // Default sorting field
        if (sortBy == null || sortBy.isBlank()) {
            sortBy = "createdAt";
        }

        // Allowed sorting fields
        Set<String> allowedSortFields = Set.of(
                "name",
                "createdAt",
                "displayOrder",
                "status",
                "id"
        );

        if (!allowedSortFields.contains(sortBy)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid sort field: " + sortBy
            );
        }

        // Sorting direction
        Sort.Direction direction =
                "desc".equalsIgnoreCase(sortDirection)
                        ? Sort.Direction.DESC
                        : Sort.Direction.ASC;

        // Create pagination request
        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(direction, sortBy)
        );

        // Normalize search
        if (search != null && search.isBlank()) {
            search = null;
        }

        // Normalize status
        if (status != null && status.isBlank()) {
            status = null;
        }

        if (status != null) {

            if (!status.equalsIgnoreCase("ACTIVE")
                    && !status.equalsIgnoreCase("INACTIVE")) {

                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Status must be ACTIVE or INACTIVE"
                );
            }

            status = status.toUpperCase();
        }

        // Execute database filtering and pagination
        return repository.findFilteredCategories(
                search,
                status,
                pageable
        );
    }

    // VALIDATE CATEGORY NAME
    private void validateName(String name) {

        if (name == null || name.trim().isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Category name is required"
            );
        }
    }

    // GENERATE UNIQUE SLUG
    private String generateUniqueSlug(String name) {

        String baseSlug = name.toLowerCase()
                .trim()
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("(^-|-$)", "");

        String slug = baseSlug;
        int count = 1;

        while (repository.existsBySlug(slug)) {
            slug = baseSlug + "-" + count;
            count++;
        }

        return slug;
    }
}