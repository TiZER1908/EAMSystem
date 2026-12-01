package ru.tizer1908.vkr.eam_system.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import ru.tizer1908.vkr.eam_system.model.SparePart;

@Repository
public interface SparePartRepository extends JpaRepository<SparePart, Long> {
    @EntityGraph(attributePaths = {"category", "unit"})
    @Query("SELECT s FROM SparePart s WHERE s.id = :id")
    Optional<SparePart> findByIdWithDetails(@Param("id") Long id);
    
    @EntityGraph(attributePaths = {"category", "unit"})
    @Query("SELECT s FROM SparePart s")
    List<SparePart> findAllWithDetails();

    @EntityGraph(attributePaths = {"category", "unit"})
    @Query("SELECT s FROM SparePart s " +
           "LEFT JOIN s.category c " + 
           "WHERE (:search = '' OR " +
           "       LOWER(s.name) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "       LOWER(s.article) LIKE LOWER(CONCAT('%', :search, '%'))) " +
           "AND (:categoryId IS NULL OR c.id = :categoryId)")
    Page<SparePart> findAllWithFilters(@Param("search") String search,
                                       @Param("categoryId") Long categoryId,
                                       Pageable pageable);
    
    
}
