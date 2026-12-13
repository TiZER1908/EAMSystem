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

import ru.tizer1908.vkr.eam_system.model.Asset;
import ru.tizer1908.vkr.eam_system.model.enums.AssetStatus;

@Repository
public interface AssetRepository extends JpaRepository<Asset, Long>  {
	
	@EntityGraph(attributePaths = {"assetType", "location", "responsibleUser"})
	@Query("SELECT a FROM Asset a")
	List<Asset> findAllWithDetails();
	
	@EntityGraph(attributePaths = {"assetType", "location", "responsibleUser"})
	@Query("SELECT a FROM Asset a WHERE " +
			"(:search IS NULL OR LOWER(a.name) LIKE LOWER(CONCAT('%', :search, '%')) " +
		       " OR LOWER(a.inventoryNumber) LIKE LOWER(CONCAT('%', :search, '%')) " +
		       " OR LOWER(a.serialNumber) LIKE LOWER(CONCAT('%', :search, '%'))) " +
		       "AND (:status IS NULL OR a.status = :status) " +
		       "AND (:responsibleUserId IS NULL OR a.responsibleUser.id = :responsibleUserId) ")
	Page<Asset> findAllWithFilters(@Param("search") String search,
	                               @Param("status") AssetStatus status,
	                               @Param("responsibleUserId") Long responsibleUserId,
	                               Pageable pageable);
	
	@EntityGraph(attributePaths = {"assetType", "location", "responsibleUser"})
	@Query("SELECT a FROM Asset a WHERE a.id = :id")
	Optional<Asset> findByIdWithDetails(@Param("id") Long id);
}
