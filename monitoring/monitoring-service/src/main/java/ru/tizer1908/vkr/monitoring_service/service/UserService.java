package ru.tizer1908.vkr.monitoring_service.service;

import ru.tizer1908.vkr.monitoring_service.dto.UserDto;
import ru.tizer1908.vkr.monitoring_service.model.User;
import ru.tizer1908.vkr.monitoring_service.model.enums.UserRole;

public interface UserService {
	User findByUsername(String username);
	boolean haveRole(UserRole role);
	void setupAdmin(UserDto dto);
}
