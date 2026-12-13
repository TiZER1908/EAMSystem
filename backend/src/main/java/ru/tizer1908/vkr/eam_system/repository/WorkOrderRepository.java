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

import ru.tizer1908.vkr.eam_system.model.WorkOrder;
import ru.tizer1908.vkr.eam_system.model.enums.WorkOrderStatus;

@Repository
public interface WorkOrderRepository extends JpaRepository<WorkOrder, Long>{
	
	@EntityGraph(attributePaths = {"request", "asset", "master", "technician"})
	@Query("SELECT wo FROM Request wo")
	List<WorkOrder> findAllWithDetails();
	
	@EntityGraph(attributePaths = {"request", "asset", "master", "technician"})
	@Query("SELECT w FROM WorkOrder w " +
	           "JOIN w.asset a " + 
	           "JOIN w.master m " + 
	           "LEFT JOIN w.request r " + 
	           "LEFT JOIN w.technician t " + 
	           "WHERE (:search = '' OR " +
	           "       LOWER(a.name) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
	           "       LOWER(a.inventoryNumber) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
	           "       (r IS NOT NULL AND (CAST(r.id AS string) LIKE CONCAT('%', :search, '%') OR LOWER(r.description) LIKE LOWER(CONCAT('%', :search, '%')))) OR " +
	           "       (t IS NOT NULL AND (LOWER(t.lastName) LIKE LOWER(CONCAT('%', :search, '%')) OR LOWER(t.firstName) LIKE LOWER(CONCAT('%', :search, '%')))) OR" +
	           "       (m IS NOT NULL AND (LOWER(m.lastName) LIKE LOWER(CONCAT('%', :search, '%')) OR LOWER(m.firstName) LIKE LOWER(CONCAT('%', :search, '%'))))) " +
	           "AND (:status IS NULL OR w.status = :status) " +
	           "AND (:technicianId IS NULL OR w.technician.id = :technicianId) " + 
	           "AND (:masterId IS NULL OR w.master.id = :masterId)")
	    Page<WorkOrder> findAllWithFilters(@Param("search") String search,
	                                       @Param("status") WorkOrderStatus status,
	                                       @Param("technicianId") Long technicianId,
	                                       @Param("masterId") Long masterId,
	                                       Pageable pageable);
	
	@EntityGraph(attributePaths = {"request", "asset", "master", "technician"})
	@Query("SELECT wo FROM WorkOrder wo WHERE wo.id = :id")
	Optional<WorkOrder> findByIdWithDetails(@Param("id") Long id);
}
