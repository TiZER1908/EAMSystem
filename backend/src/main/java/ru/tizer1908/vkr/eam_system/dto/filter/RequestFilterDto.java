package ru.tizer1908.vkr.eam_system.dto.filter;

import lombok.Data;

@Data
public class RequestFilterDto {
	private String search;
	private String status;
	private String priority;
	private Long authorId;
	private int page = 1;
	private int size = 10;
}
