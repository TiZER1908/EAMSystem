package ru.tizer1908.vkr.eam_system.dto;

import lombok.Data;

@Data
public class PasswordDto {
	private String currentPassword;
	private String newPassword;
}
