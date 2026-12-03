package com.cityspace.categorymanagement.repository;

import com.cityspace.categorymanagement.entity.Category;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface CategoryRepository extends JpaRepository<Category, Long> {

    List<Category> findByDeletedAtIsNull();

    List<Category> findByParent_IdAndDeletedAtIsNull(Long parentId);

    Optional<Category> findBySlug(String slug);

    boolean existsBySlug(String slug);

    @Query("""
        SELECT c FROM Category c
        WHERE c.deletedAt IS NULL
        AND (:status IS NULL OR c.status = :status)
        AND (
            :search IS NULL
            OR LOWER(c.name) LIKE LOWER(CONCAT('%', :search, '%'))
            OR LOWER(c.slug) LIKE LOWER(CONCAT('%', :search, '%'))
        )
        """)
    Page<Category> findFilteredCategories(
            @Param("search") String search,
            @Param("status") String status,
            Pageable pageable
    );
}