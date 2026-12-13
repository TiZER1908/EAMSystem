package ru.tizer1908.vkr.monitoring_service.mapper;

import ru.tizer1908.vkr.monitoring_service.dto.UserDto;
import ru.tizer1908.vkr.monitoring_service.model.User;

public class UserMapper {
	public static UserDto toDto(User user) {
		UserDto dto = new UserDto();
		dto.setId(user.getId());
		dto.setUsername(user.getUsername());
        dto.setLastName(user.getLastName());
        dto.setFirstName(user.getFirstName());
        dto.setMiddleName(user.getMiddleName());
        dto.setRole(user.getRole());
		return dto;
	}
	
}
