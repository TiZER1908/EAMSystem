package ru.tizer1908.vkr.eam_system.mapper;

import ru.tizer1908.vkr.eam_system.dto.UserDto;
import ru.tizer1908.vkr.eam_system.dto.shorts.UserShortDto;
import ru.tizer1908.vkr.eam_system.model.User;

public class UserMapper {
	public static UserDto toDto(User user) {
		UserDto dto = new UserDto();
		dto.setId(user.getId());
		dto.setUsername(user.getUsername());
		dto.setEmail(user.getEmail());
        dto.setLastName(user.getLastName());
        dto.setFirstName(user.getFirstName());
        dto.setMiddleName(user.getMiddleName());
        dto.setPhone(user.getPhone());
        dto.setRole(user.getRole());
        dto.setStatus(user.getStatus());
        dto.setCreatedAt(user.getCreatedAt());
        dto.setUpdatedAt(user.getUpdatedAt());
		return dto;
	}
	
	public static UserShortDto toShortDto(User user) {
        if (user == null) return null;
        UserShortDto dto = new UserShortDto();
        dto.setId(user.getId());
        dto.setLastName(user.getLastName());
        dto.setFirstName(user.getFirstName());
        dto.setMiddleName(user.getMiddleName());
        dto.setRole(user.getRole());
        return dto;
    }
}
