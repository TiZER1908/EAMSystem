package ru.tizer1908.vkr.eam_system.dto.filter;

import lombok.Data;

@Data
public class WorkOrderFilterDto {
	private String search;
	private String status;
	private Long masterId;
	private Long technicianId;
	private int page = 1;
	private int size = 10;
}
