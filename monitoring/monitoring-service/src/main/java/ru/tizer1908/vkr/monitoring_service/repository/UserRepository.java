package ru.tizer1908.vkr.monitoring_service.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import ru.tizer1908.vkr.monitoring_service.model.User;
import ru.tizer1908.vkr.monitoring_service.model.enums.UserRole;

@Repository
public interface UserRepository extends JpaRepository<User, Long>{

	Optional<User> findByUsername(String username);
	boolean existsByRole(UserRole admin);

}
