package ru.tizer1908.vkr.eam_system.service;

import ru.tizer1908.vkr.eam_system.dto.UserDto;
import ru.tizer1908.vkr.eam_system.model.User;
import ru.tizer1908.vkr.eam_system.model.enums.UserRole;

public interface UserService {
	User findByUsername(String username);
	boolean haveRole(UserRole role);
	void setupAdmin(UserDto dto);
}
