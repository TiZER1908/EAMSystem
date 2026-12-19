package ru.tizer1908.vkr.eam_system.service;

import java.util.List;

import org.springframework.data.domain.Page;

import ru.tizer1908.vkr.eam_system.dto.WorkOrderDto;
import ru.tizer1908.vkr.eam_system.dto.WorkOrderSparePartDto;
import ru.tizer1908.vkr.eam_system.dto.WorkOrderTaskDto;
import ru.tizer1908.vkr.eam_system.dto.filter.WorkOrderFilterDto;
import ru.tizer1908.vkr.eam_system.dto.view.WorkOrderDetailViewDto;
import ru.tizer1908.vkr.eam_system.dto.view.WorkOrderViewDto;

public interface WorkOrderService {
	List<WorkOrderViewDto> getAllWorkOrders();
	Page<WorkOrderViewDto> getAllWorkOrders(WorkOrderFilterDto filter);
	WorkOrderDetailViewDto findByIdWithDetail(Long id);
	WorkOrderDto createWorkOrder(WorkOrderDto dto, String username);
	WorkOrderDto updateWorkOrder(Long id, WorkOrderDto dto);
	void deleteWorkOrder(Long id);
	WorkOrderDto changeStatus(Long id, WorkOrderDto dto);
	void addSparePart(Long id, WorkOrderSparePartDto workOrderSparePartDto);
	void updateSparePartPlannedQuantity(Long id, Long wospId, WorkOrderSparePartDto workOrderSparePartDto);
	void updateSparePartActualQuantity(Long id, Long wospId, WorkOrderSparePartDto workOrderSparePartDto);
	void removeSparePart(Long id, Long workOrderSparePartId);
	void addTask(Long id, WorkOrderTaskDto dto);
	void updateTask(Long id, Long taskId, WorkOrderTaskDto dto);
	void completeTask(Long id, Long taskId);
	void cancelTask(Long id, Long taskId);
	void toggleTask(Long id, Long taskId);
	void removeTask(Long id, Long taskId);

}
