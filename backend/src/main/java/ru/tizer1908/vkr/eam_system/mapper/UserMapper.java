package ru.tizer1908.vkr.eam_system.mapper;

import ru.tizer1908.vkr.eam_system.dto.shorts.UserShortDto;
import ru.tizer1908.vkr.eam_system.model.User;

public class UserMapper {
	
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
