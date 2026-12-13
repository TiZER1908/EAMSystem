package ru.tizer1908.vkr.eam_system.service;

import org.springframework.data.domain.Page;

import ru.tizer1908.vkr.eam_system.dto.PasswordDto;
import ru.tizer1908.vkr.eam_system.dto.UserDto;
import ru.tizer1908.vkr.eam_system.dto.filter.UserFilterDto;
import ru.tizer1908.vkr.eam_system.model.enums.UserRole;
import ru.tizer1908.vkr.eam_system.model.enums.UserStatus;

public interface UserService {
	UserDto findByUsername(String username);
	boolean haveRole(UserRole role);
	void setupAdmin(UserDto dto);
	Page<UserDto> getUsers(UserFilterDto filter);
	UserDto getUser(Long Id);
	UserDto createUser(UserDto dto);
	UserDto updateUser(Long Id, UserDto dto);
	UserDto updateProfile(Long id, UserDto userDto);
	void changePassword(Long Id, String password);
	void changePassword(Long Id, PasswordDto password);
	void setStatus(Long Id, UserStatus status);
	void deleteUser(Long Id);
	
}
