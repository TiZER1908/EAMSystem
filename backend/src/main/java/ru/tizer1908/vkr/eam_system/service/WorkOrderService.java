package ru.tizer1908.vkr.eam_system.service;

import java.util.List;

import org.springframework.data.domain.Page;

import ru.tizer1908.vkr.eam_system.dto.WorkOrderDto;
import ru.tizer1908.vkr.eam_system.dto.filter.WorkOrderFilterDto;
import ru.tizer1908.vkr.eam_system.dto.view.WorkOrderViewDto;

public interface WorkOrderService {
	List<WorkOrderViewDto> getAllWorkOrders();
	Page<WorkOrderViewDto> getAllWorkOrders(WorkOrderFilterDto filter);
	WorkOrderViewDto findById(Long id);
	WorkOrderDto createWorkOrder(WorkOrderDto dto, String username);
	WorkOrderDto updateWorkOrder(Long id, WorkOrderDto dto);
	void deleteWorkOrder(Long id);
}
