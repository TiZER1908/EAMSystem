package ru.tizer1908.vkr.monitoring_service.dto;

import lombok.Data;
import ru.tizer1908.vkr.monitoring_service.model.enums.UserRole;

@Data
public class UserDto {
	private Long id;
	private String username;
	private String password;
	private String lastName;
	private String firstName;
	private String middleName;
	private UserRole role;

	
}
