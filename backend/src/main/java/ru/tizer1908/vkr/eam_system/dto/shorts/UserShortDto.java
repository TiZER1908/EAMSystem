package ru.tizer1908.vkr.eam_system.dto.shorts;

import lombok.Data;
import ru.tizer1908.vkr.eam_system.model.enums.UserRole;

@Data
public class UserShortDto {
	private Long id;
	private String lastName;
	private String firstName;
	private String middleName;
	private UserRole role;
}
