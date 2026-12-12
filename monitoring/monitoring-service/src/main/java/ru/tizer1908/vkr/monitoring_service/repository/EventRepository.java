package ru.tizer1908.vkr.monitoring_service.repository;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import ru.tizer1908.vkr.monitoring_service.model.Event;
import ru.tizer1908.vkr.monitoring_service.model.enums.EventType;

public interface EventRepository extends JpaRepository<Event, Long>{
	
	@Query("SELECT e FROM Event e WHERE " +
			"(:search = '' OR LOWER(e.message) LIKE LOWER(CONCAT('%', :search, '%'))) " +
			"AND (:type IS NULL OR e.type = :type) " +
			"ORDER BY e.timestamp DESC")
	Page<Event> findAllWithFilters(@Param("search") String search,
	                                   @Param("type") EventType type,
	                                   Pageable pageable);
	
	Optional<Event> findFirstByMessageOrderByTimestampDesc(String message);
}
