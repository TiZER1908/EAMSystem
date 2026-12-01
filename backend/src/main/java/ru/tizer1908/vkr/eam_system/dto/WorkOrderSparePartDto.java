package ru.tizer1908.vkr.eam_system.dto;

import lombok.Data;

@Data
public class WorkOrderSparePartDto {
	private Long id;
	private Long workOrderId;
	private Long sparePartId;
	private Integer plannedQuantity;
	private Integer actualQuantity;
	private boolean isPlanned;
}
