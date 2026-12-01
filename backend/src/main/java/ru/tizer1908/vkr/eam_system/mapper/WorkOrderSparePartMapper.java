package ru.tizer1908.vkr.eam_system.mapper;

import ru.tizer1908.vkr.eam_system.dto.WorkOrderSparePartDto;
import ru.tizer1908.vkr.eam_system.dto.view.WorkOrderSparePartViewDto;
import ru.tizer1908.vkr.eam_system.model.WorkOrderSparePart;

public class WorkOrderSparePartMapper {
	
	private static <T extends WorkOrderSparePartDto> T fillWorkOrderSparePart(WorkOrderSparePart wosp, T dto) {
		dto.setId(wosp.getId());
		dto.setWorkOrderId(wosp.getWorkOrder().getId());
		dto.setSparePartId(wosp.getSparePart().getId());
		dto.setPlannedQuantity(wosp.getPlannedQuantity());
		dto.setActualQuantity(wosp.getActualQuantity());
		dto.setPlanned(wosp.getIsPlanned());
		return dto;
	}
	
	public static WorkOrderSparePartDto toDto(WorkOrderSparePart wosp) {
		WorkOrderSparePartDto dto = fillWorkOrderSparePart(wosp, new WorkOrderSparePartDto());
		return dto;
	}
	
	public static WorkOrderSparePartViewDto toViewDto(WorkOrderSparePart wosp) {
		WorkOrderSparePartViewDto dto = fillWorkOrderSparePart(wosp, new WorkOrderSparePartViewDto());
		dto.setSparePartName(wosp.getSparePart().getName());
		return dto;
	}
}
