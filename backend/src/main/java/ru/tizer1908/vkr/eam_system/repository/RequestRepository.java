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

import ru.tizer1908.vkr.eam_system.model.Request;
import ru.tizer1908.vkr.eam_system.model.enums.RequestPriority;
import ru.tizer1908.vkr.eam_system.model.enums.RequestStatus;

@Repository
public interface RequestRepository extends JpaRepository<Request, Long>{
	
	@EntityGraph(attributePaths = {"asset", "author"})
	@Query("SELECT r FROM Request r")
	List<Request> findAllWithDetails();
	
	@EntityGraph(attributePaths = {"asset", "author"})
	@Query("SELECT r FROM Request r " +
	           "JOIN r.asset a " +
	           "JOIN r.author u " +
	           "WHERE (:search = '' OR " +
	           "       LOWER(a.name) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
	           "       LOWER(a.inventoryNumber) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
	           "       LOWER(u.lastName) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
	           "       LOWER(u.firstName) LIKE LOWER(CONCAT('%', :search, '%'))) " +
	           "AND (:authorId IS NULL OR r.author.id = :authorId) " +
	           "AND (:priority IS NULL OR r.priority = :priority) " +
	           "AND (:status IS NULL OR r.status = :status)")
	Page<Request> findAllWithFilters(@Param("search") String search,
	                               @Param("status") RequestStatus status,
	                               @Param("priority") RequestPriority priority,
	                               @Param("authorId") Long authorId,
	                               Pageable pageable);
	
	@EntityGraph(attributePaths = {"asset", "author"})
	@Query("SELECT r FROM Request r WHERE r.id = :id")
	Optional<Request> findByIdWithDetails(@Param("id") Long id);
}
