package ru.tizer1908.vkr.eam_system.service.impl;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import ru.tizer1908.vkr.eam_system.dto.WorkOrderDto;
import ru.tizer1908.vkr.eam_system.dto.filter.WorkOrderFilterDto;
import ru.tizer1908.vkr.eam_system.dto.view.WorkOrderViewDto;
import ru.tizer1908.vkr.eam_system.exception.ResourceNotFoundException;
import ru.tizer1908.vkr.eam_system.exception.ValidationException;
import ru.tizer1908.vkr.eam_system.mapper.WorkOrderMapper;
import ru.tizer1908.vkr.eam_system.model.Asset;
import ru.tizer1908.vkr.eam_system.model.Request;
import ru.tizer1908.vkr.eam_system.model.User;
import ru.tizer1908.vkr.eam_system.model.WorkOrder;
import ru.tizer1908.vkr.eam_system.model.enums.WorkOrderStatus;
import ru.tizer1908.vkr.eam_system.repository.AssetRepository;
import ru.tizer1908.vkr.eam_system.repository.RequestRepository;
import ru.tizer1908.vkr.eam_system.repository.UserRepository;
import ru.tizer1908.vkr.eam_system.repository.WorkOrderRepository;
import ru.tizer1908.vkr.eam_system.service.WorkOrderService;

@Service 
@RequiredArgsConstructor
public class WorkOrderServiceImpl implements WorkOrderService {
	
	private final WorkOrderRepository workOrderRepository;
	private final RequestRepository requestRepository;
	private final AssetRepository assetRepository;
	private final UserRepository userRepository;
	
	@Override
	@Transactional(readOnly = true)
	public List<WorkOrderViewDto> getAllWorkOrders() {
		return workOrderRepository.findAllWithDetails().stream()
				.map(WorkOrderMapper::toViewDto).toList();
	}

	@Override
	@Transactional(readOnly = true)
	public Page<WorkOrderViewDto> getAllWorkOrders(WorkOrderFilterDto filter) {
		int pageNumber = (filter.getPage() > 0)	? filter.getPage() - 1 : 0;
	    int pageSize = (filter.getSize() > 0) ? filter.getSize() : 20;
	    Pageable pageable = PageRequest.of(pageNumber, pageSize, Sort.by("createdAt").descending());
	    WorkOrderStatus status = null;
	    if (filter.getStatus() != null && !"ALL".equalsIgnoreCase(filter.getStatus())) {
	        try {
	            status = WorkOrderStatus.valueOf(filter.getStatus());
	        } catch (IllegalArgumentException e) {
	            throw new ValidationException("Недопустимый статус: " + filter.getStatus());
	        }
	    }
	    String search = (filter.getSearch() != null && !filter.getSearch().isBlank())
	            ? filter.getSearch().trim()	: "";
	    Page<WorkOrder> workOrderPage = workOrderRepository.findAllWithFilters(search, status, filter.getTechnicianId(), pageable);
		return workOrderPage.map(WorkOrderMapper::toViewDto);
	}

	@Override
	@Transactional(readOnly = true)
	public WorkOrderViewDto findById(Long id) {
		return WorkOrderMapper.toViewDto(workOrderRepository.findByIdWithDetails(id)
				.orElseThrow(() -> new ResourceNotFoundException("Наряд не найден")));
	}

	@Override
	@Transactional
	public WorkOrderDto createWorkOrder(WorkOrderDto dto, String username) {
		
		WorkOrder workOrder = new WorkOrder();
		
		if (dto.getRequestId() != null) {
			Request request = requestRepository.findById(dto.getRequestId())
					.orElseThrow(() -> new ResourceNotFoundException("Заявка не найдена"));
			workOrder.setRequest(request);
		}
		else {
			workOrder.setRequest(null);
		}
		
		if (dto.getRequestId() != null) {
		    Request request = requestRepository.findById(dto.getRequestId())
		    		.orElseThrow(() -> new ResourceNotFoundException("Актив не найден"));
		    workOrder.setRequest(request);
		    workOrder.setAsset(request.getAsset()); 
		} else {
			if (dto.getAssetId() == null) {
				throw new ValidationException("assetId обязателен");
			}
		    Asset asset = assetRepository.findById(dto.getAssetId())
		    		.orElseThrow(() -> new ResourceNotFoundException("Актив не найден"));
		    workOrder.setAsset(asset);
		    workOrder.setRequest(null);
		}
		
		User master = userRepository.findByUsername(username)
				.orElseThrow(() -> new ResourceNotFoundException("Пользователь не найден"));
		workOrder.setMaster(master);
		workOrder.setStatus(WorkOrderStatus.DRAFT);
		workOrder.setPlannedStartDate(dto.getPlannedStartDate());
		workOrder.setPlannedEndDate(dto.getPlannedEndDate());
		
		return WorkOrderMapper.toViewDto(workOrderRepository.save(workOrder));
	}

	@Override
	@Transactional
	public WorkOrderDto updateWorkOrder(Long id, WorkOrderDto dto) {
		WorkOrder workOrder = workOrderRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Наряд не найден"));
		workOrder.setPlannedStartDate(dto.getPlannedStartDate());
		workOrder.setPlannedEndDate(dto.getPlannedEndDate());
		return WorkOrderMapper.toViewDto(workOrderRepository.save(workOrder));
	}

	@Override
	@Transactional
	public void deleteWorkOrder(Long id) {
		WorkOrder workOrder = workOrderRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Наряд не найден"));
		workOrderRepository.delete(workOrder);
	}

}
