package ru.tizer1908.vkr.eam_system.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

import lombok.Data;
import ru.tizer1908.vkr.eam_system.model.enums.WorkOrderStatus;

@Data
public class WorkOrderDto {
	private Long id;
	private Long requestId;
	private Long assetId;
	private Long masterId;
	private Long technicianId;
	private WorkOrderStatus status; 
	private LocalDate plannedStartDate;
	private LocalDate plannedEndDate;
	private LocalDateTime actualStartDate;
	private LocalDateTime actualEndDate;
	private String cancelReason;
	private LocalDateTime createdAt;
	private LocalDateTime updatedAt;
}
