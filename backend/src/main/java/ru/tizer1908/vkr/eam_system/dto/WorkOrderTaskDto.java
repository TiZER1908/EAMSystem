package ru.tizer1908.vkr.eam_system.dto;

import java.time.LocalDateTime;

import lombok.Data;

@Data
public class WorkOrderTaskDto {
	private Long id;
	private String name;
	private String volume;
	private Boolean isCompleted;
	private LocalDateTime completedAt;
	private Integer sortOrder;
}
