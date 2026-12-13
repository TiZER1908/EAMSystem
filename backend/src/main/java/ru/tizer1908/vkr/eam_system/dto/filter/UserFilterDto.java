package ru.tizer1908.vkr.eam_system.dto.filter;

import lombok.Data;

@Data
public class UserFilterDto {
	private String search;
	private String role;
	private String status;
	private int page = 1;
	private int size = 10;
}
