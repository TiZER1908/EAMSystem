package ru.tizer1908.vkr.eam_system.dto.filter;

import lombok.Data;

@Data
public class SparePartFilterDto {
	private String search;
	private Long categoryId;
	private int page = 1;
	private int size = 10;
}
