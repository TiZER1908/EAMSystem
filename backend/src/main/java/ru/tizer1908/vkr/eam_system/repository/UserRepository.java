package ru.tizer1908.vkr.eam_system.repository;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import ru.tizer1908.vkr.eam_system.model.User;
import ru.tizer1908.vkr.eam_system.model.enums.UserRole;
import ru.tizer1908.vkr.eam_system.model.enums.UserStatus;

@Repository
public interface UserRepository extends JpaRepository<User, Long>{

	Optional<User> findByUsername(String username);
	
	boolean existsByRole(UserRole admin);
	
	@Query("SELECT u FROM User u WHERE " +
			"(:search = '' OR " +
			"   LOWER(u.username) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
			"   LOWER(u.lastName) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
			"   LOWER(u.firstName) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
			"   LOWER(u.email) LIKE LOWER(CONCAT('%', :search, '%'))) " +
			"AND (:role IS NULL OR u.role = :role) " +
			"AND (:status IS NULL OR u.status = :status)")
	Page<User> findAllWithFilters(@Param("search") String search,
	                              @Param("role") UserRole role,
	                              @Param("status") UserStatus status,
	                              Pageable pageable);
}
