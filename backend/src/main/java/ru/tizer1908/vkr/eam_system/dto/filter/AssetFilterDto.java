package ru.tizer1908.vkr.eam_system.dto.filter;

import lombok.Data;

@Data
public class AssetFilterDto {
	private String search;
	private String status;
	private Long responsibleUserId;
	private int page = 1;
	private int size = 10;
}

