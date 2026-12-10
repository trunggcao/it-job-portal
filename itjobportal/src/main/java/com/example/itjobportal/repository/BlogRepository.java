package com.example.itjobportal.repository;

import com.example.itjobportal.entity.Blog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface BlogRepository extends JpaRepository<Blog,Long> {
    Page<Blog> findByCategoryId(Long categoryId, Pageable pageable);

    Page<Blog> findByPublishedTrue(Pageable pageable);

    Page<Blog> findByCategoryIdAndPublishedTrue(Long categoryId, Pageable pageable);

    Blog findByIdAndPublishedTrue(Long id);

    @Query("""
        SELECT b FROM Blog b
        WHERE b.published = true
        AND (:categoryId IS NULL OR b.category.id = :categoryId)
        AND (:keyword IS NULL OR LOWER(b.title) LIKE LOWER(CONCAT('%', :keyword, '%')))
    """)
    Page<Blog> searchPublishedBlogs(
            @Param("categoryId") Long categoryId,
            @Param("keyword") String keyword,
            Pageable pageable
    );
}
