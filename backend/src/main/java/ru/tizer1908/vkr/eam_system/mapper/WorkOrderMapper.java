package ru.tizer1908.vkr.eam_system.mapper;

import ru.tizer1908.vkr.eam_system.dto.WorkOrderDto;
import ru.tizer1908.vkr.eam_system.dto.view.WorkOrderDetailViewDto;
import ru.tizer1908.vkr.eam_system.dto.view.WorkOrderViewDto;
import ru.tizer1908.vkr.eam_system.model.WorkOrder;

public class WorkOrderMapper {
	private static <T extends WorkOrderDto> T fillWorkOrder (WorkOrder workOrder, T dto) {
		dto.setId(workOrder.getId());
		dto.setRequestId(
				workOrder.getRequest() != null ? workOrder.getRequest().getId() : null);
		dto.setAssetId(workOrder.getAsset().getId());
		dto.setMasterId(workOrder.getMaster().getId());
		dto.setTechnicianId(
				workOrder.getTechnician() != null ? workOrder.getTechnician().getId() : null);
		dto.setStatus(workOrder.getStatus());
		dto.setPlannedStartDate(workOrder.getPlannedStartDate());
		dto.setPlannedEndDate(workOrder.getPlannedEndDate());
		dto.setActualStartDate(workOrder.getActualStartDate());
		dto.setActualEndDate(workOrder.getActualEndDate());
		dto.setCancelReason(workOrder.getCancelReason());
		dto.setCreatedAt(workOrder.getCreatedAt());
		dto.setUpdatedAt(workOrder.getUpdatedAt());
		return dto;
	}
	
	public static WorkOrderDto toDto(WorkOrder workOrder) {
		WorkOrderDto dto = fillWorkOrder(workOrder, new WorkOrderDto());
		return dto;
	}
	
	public static WorkOrderViewDto toViewDto(WorkOrder workOrder) {
		WorkOrderViewDto dto = fillWorkOrder(workOrder, new WorkOrderViewDto());
		dto.setRequest(RequestMapper.toShortDto(workOrder.getRequest()));
		dto.setAsset(AssetMapper.toShortDto(workOrder.getAsset()));
		dto.setMaster(UserMapper.toShortDto(workOrder.getMaster()));
		dto.setTechnician(UserMapper.toShortDto(workOrder.getTechnician()));
		return dto;
	}
	
	public static WorkOrderDetailViewDto toDetailViewDto(WorkOrder workOrder) {
		WorkOrderDetailViewDto dto = fillWorkOrder(workOrder, new WorkOrderDetailViewDto());
		dto.setRequest(RequestMapper.toShortDto(workOrder.getRequest()));
		dto.setAsset(AssetMapper.toShortDto(workOrder.getAsset()));
		dto.setMaster(UserMapper.toShortDto(workOrder.getMaster()));
		dto.setTechnician(UserMapper.toShortDto(workOrder.getTechnician()));
		return dto;
	}
}
