package ru.tizer1908.vkr.eam_system.service.impl;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import ru.tizer1908.vkr.eam_system.dto.RequestDto;
import ru.tizer1908.vkr.eam_system.dto.WorkOrderDto;
import ru.tizer1908.vkr.eam_system.dto.WorkOrderSparePartDto;
import ru.tizer1908.vkr.eam_system.dto.WorkOrderTaskDto;
import ru.tizer1908.vkr.eam_system.dto.filter.WorkOrderFilterDto;
import ru.tizer1908.vkr.eam_system.dto.view.WorkOrderDetailViewDto;
import ru.tizer1908.vkr.eam_system.dto.view.WorkOrderSparePartViewDto;
import ru.tizer1908.vkr.eam_system.dto.view.WorkOrderViewDto;
import ru.tizer1908.vkr.eam_system.exception.ResourceNotFoundException;
import ru.tizer1908.vkr.eam_system.exception.ValidationException;
import ru.tizer1908.vkr.eam_system.mapper.WorkOrderMapper;
import ru.tizer1908.vkr.eam_system.mapper.WorkOrderSparePartMapper;
import ru.tizer1908.vkr.eam_system.mapper.WorkOrderTaskMapper;
import ru.tizer1908.vkr.eam_system.model.Asset;
import ru.tizer1908.vkr.eam_system.model.Request;
import ru.tizer1908.vkr.eam_system.model.SparePart;
import ru.tizer1908.vkr.eam_system.model.User;
import ru.tizer1908.vkr.eam_system.model.WorkOrder;
import ru.tizer1908.vkr.eam_system.model.WorkOrderSparePart;
import ru.tizer1908.vkr.eam_system.model.WorkOrderTask;
import ru.tizer1908.vkr.eam_system.model.enums.RequestStatus;
import ru.tizer1908.vkr.eam_system.model.enums.WorkOrderStatus;
import ru.tizer1908.vkr.eam_system.repository.AssetRepository;
import ru.tizer1908.vkr.eam_system.repository.RequestRepository;
import ru.tizer1908.vkr.eam_system.repository.SparePartRepository;
import ru.tizer1908.vkr.eam_system.repository.UserRepository;
import ru.tizer1908.vkr.eam_system.repository.WorkOrderRepository;
import ru.tizer1908.vkr.eam_system.repository.WorkOrderSparePartRepository;
import ru.tizer1908.vkr.eam_system.repository.WorkOrderTaskRepository;
import ru.tizer1908.vkr.eam_system.service.RequestService;
import ru.tizer1908.vkr.eam_system.service.WorkOrderService;

@Service 
@RequiredArgsConstructor
public class WorkOrderServiceImpl implements WorkOrderService {
	
	private final WorkOrderRepository workOrderRepository;
	private final RequestRepository requestRepository;
	private final AssetRepository assetRepository;
	private final UserRepository userRepository;
	private final SparePartRepository sparePartRepository;
	private final WorkOrderSparePartRepository workOrderSparePartRepository;
	private final WorkOrderTaskRepository workOrderTaskRepository;
	
	private final RequestService requestService;
	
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
	    Page<WorkOrder> workOrderPage = workOrderRepository.findAllWithFilters(search, 
	    		status, 
	    		filter.getTechnicianId(), 
	    		filter.getMasterId(), 
	    		pageable);
		return workOrderPage.map(WorkOrderMapper::toViewDto);
	}

	@Override
	@Transactional(readOnly = true)
	public WorkOrderDetailViewDto findByIdWithDetail(Long id) {
		WorkOrderDetailViewDto dto = WorkOrderMapper.toDetailViewDto(workOrderRepository.findByIdWithDetails(id)
				.orElseThrow(() -> new ResourceNotFoundException("Наряд не найден")));
		
		List<WorkOrderTaskDto> workOrderTasks = workOrderTaskRepository.findAllByWorkOrderIdOrderBySortOrderAsc(id).stream()
				.map(WorkOrderTaskMapper::toDto).toList();;
				
		List<WorkOrderSparePartViewDto> workOrderSpareParts = workOrderSparePartRepository.findAllByWorkOrderId(id).stream()
				.map(WorkOrderSparePartMapper::toViewDto).toList();
		
		dto.setTasks(workOrderTasks);
		dto.setSpareParts(workOrderSpareParts);
		return dto;
	}

	@Override
	@Transactional
	public WorkOrderDto createWorkOrder(WorkOrderDto dto, String username) {
		
		WorkOrder workOrder = new WorkOrder();
		
		if (dto.getRequestId() != null) {
			Request request = requestRepository.findById(dto.getRequestId())
					.orElseThrow(() -> new ResourceNotFoundException("Заявка не найдена"));
			workOrder.setRequest(request);
			RequestDto requestDto = new RequestDto();
			requestDto.setStatus(RequestStatus.ACCEPTED);
			requestService.updateRequest(request.getId(), requestDto);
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
		User technician = userRepository.findById(dto.getTechnicianId()).orElse(null);
		workOrder.setTechnician(technician);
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
		User technician = null;
		if (dto.getTechnicianId() != null)
			technician = userRepository.findById(dto.getTechnicianId())
					.orElseThrow(() -> new ResourceNotFoundException("Пользователь не найден"));
		workOrder.setTechnician(technician);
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
	
	@Override
	@Transactional
	public void addSparePart(Long id, WorkOrderSparePartDto workOrderSparePartDto) {
		WorkOrder workOrder = workOrderRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Наряд не найден"));
		SparePart sparePart = sparePartRepository.findByIdWithDetails(workOrderSparePartDto.getSparePartId())
				.orElseThrow(() -> new ResourceNotFoundException("Запчасть не найдена"));
		WorkOrderSparePart workOrderSparePart = new WorkOrderSparePart();
		workOrderSparePart.setWorkOrder(workOrder);
		workOrderSparePart.setSparePart(sparePart);
		workOrderSparePart.setPlannedQuantity(workOrderSparePartDto.getPlannedQuantity());
		workOrderSparePartRepository.save(workOrderSparePart);
	}
	
	@Override
	@Transactional
	public void updateSparePartPlannedQuantity(Long id, Long wospId, WorkOrderSparePartDto workOrderSparePartDto) {
		WorkOrder workOrder = workOrderRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Наряд не найден"));
		WorkOrderSparePart workOrderSparePart = workOrderSparePartRepository.findById(wospId)
				.orElseThrow(() -> new ResourceNotFoundException("Запчасть в Наряде не найдена"));
		if (workOrderSparePart.getWorkOrder() != workOrder) {
			throw new ResourceNotFoundException("Запчасть в Наряде не найдена");
		}
		workOrderSparePart.setPlannedQuantity(workOrderSparePartDto.getPlannedQuantity());
		workOrderSparePartRepository.save(workOrderSparePart);
	}
	
	@Override
	@Transactional
	public void updateSparePartActualQuantity(Long id, Long wospId, WorkOrderSparePartDto workOrderSparePartDto) {
		WorkOrder workOrder = workOrderRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Наряд не найден"));
		WorkOrderSparePart workOrderSparePart = workOrderSparePartRepository.findById(wospId)
				.orElseThrow(() -> new ResourceNotFoundException("Запчасть в Наряде не найдена"));
		if (workOrderSparePart.getWorkOrder() != workOrder) {
			throw new ResourceNotFoundException("Запчасть в Наряде не найдена");
		}
		workOrderSparePart.setActualQuantity(workOrderSparePartDto.getActualQuantity());
		workOrderSparePartRepository.save(workOrderSparePart);
	}
	
	@Override
	@Transactional
	public WorkOrderDto changeStatus(Long id, WorkOrderDto dto) {
		WorkOrder workOrder = workOrderRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Наряд не найден"));
		if (dto.getStatus() == WorkOrderStatus.CANCELLED)
			workOrder.setCancelReason(dto.getCancelReason());
		else if (workOrder.getStatus() == WorkOrderStatus.ASSIGNED 
				&& dto.getStatus() == WorkOrderStatus.IN_PROGRESS) {
			workOrder.setActualStartDate(LocalDateTime.now());
			RequestDto requestDto = new RequestDto();
			requestDto.setStatus(RequestStatus.IN_PROGRESS);
			requestService.updateRequest(workOrder.getRequest().getId(), requestDto);
		}
			
		else if (dto.getStatus() == WorkOrderStatus.CLOSED)
		{
			workOrder.setActualEndDate(LocalDateTime.now());
			RequestDto requestDto = new RequestDto();
			requestDto.setStatus(RequestStatus.CLOSED);
			requestService.updateRequest(workOrder.getRequest().getId(), requestDto);
		}
			
		workOrder.setStatus(dto.getStatus());
		return WorkOrderMapper.toViewDto(workOrderRepository.save(workOrder));
	}
	
	@Override
	@Transactional
	public void removeSparePart(Long id, Long workOrderSparePartId) {
		WorkOrder workOrder = workOrderRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Наряд не найден"));
		WorkOrderSparePart workOrderSparePart = workOrderSparePartRepository.findById(workOrderSparePartId)
				.orElseThrow(() -> new ResourceNotFoundException("Запчасть в Наряде не найдена"));
		if (workOrderSparePart.getWorkOrder() != workOrder) {
			throw new ResourceNotFoundException("Запчасть в Наряде не найдена");
		}
		workOrderSparePartRepository.delete(workOrderSparePart);
	}

	@Override
	@Transactional
	public void addTask(Long id, WorkOrderTaskDto dto) {
		WorkOrder workOrder = workOrderRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Наряд не найден"));
		WorkOrderTask wot = new WorkOrderTask();
		wot.setWorkOrder(workOrder);
		wot.setSortOrder(dto.getSortOrder());
		wot.setName(dto.getName());
		wot.setVolume(dto.getVolume());
		workOrderTaskRepository.save(wot);
	}

	@Override
	@Transactional
	public void updateTask(Long id, Long taskId, WorkOrderTaskDto dto) {
		WorkOrder workOrder = workOrderRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Наряд не найден"));
		WorkOrderTask wot = workOrderTaskRepository.findById(taskId)
				.orElseThrow(() -> new ResourceNotFoundException("Задание Наряда не найдено"));
		
		if (wot.getWorkOrder() != workOrder) {
			throw new ResourceNotFoundException("Задание в Наряде не найдено");
		}
		wot.setName(dto.getName());
		wot.setVolume(dto.getVolume());
		workOrderTaskRepository.save(wot);
	}
	
	@Override
	@Transactional
	public void completeTask(Long id, Long taskId) {
		WorkOrder workOrder = workOrderRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Наряд не найден"));
		WorkOrderTask wot = workOrderTaskRepository.findById(taskId)
				.orElseThrow(() -> new ResourceNotFoundException("Задание Наряда не найдено"));
		
		if (wot.getWorkOrder() != workOrder) {
			throw new ResourceNotFoundException("Задание в Наряде не найдено");
		}
		wot.setIsCompleted(true);
		wot.setCompletedAt(LocalDateTime.now());
		workOrderTaskRepository.save(wot);
	}
	
	@Override
	@Transactional
	public void cancelTask(Long id, Long taskId) {
		WorkOrder workOrder = workOrderRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Наряд не найден"));
		WorkOrderTask wot = workOrderTaskRepository.findById(taskId)
				.orElseThrow(() -> new ResourceNotFoundException("Задание Наряда не найдено"));
		
		if (wot.getWorkOrder() != workOrder) {
			throw new ResourceNotFoundException("Задание в Наряде не найдено");
		}
		wot.setIsCompleted(false);
		wot.setCompletedAt(null);
		workOrderTaskRepository.save(wot);
	}
	
	@Override
	@Transactional
	public void toggleTask(Long id, Long taskId) {
		WorkOrder workOrder = workOrderRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Наряд не найден"));
		WorkOrderTask wot = workOrderTaskRepository.findById(taskId)
				.orElseThrow(() -> new ResourceNotFoundException("Задание Наряда не найдено"));
		
		if (wot.getWorkOrder() != workOrder) {
			throw new ResourceNotFoundException("Задание в Наряде не найдено");
		}
		if (wot.getIsCompleted() == true) {
			wot.setIsCompleted(false);
			wot.setCompletedAt(null);
		}
		else {
			wot.setIsCompleted(true);
			wot.setCompletedAt(LocalDateTime.now());
		}
		workOrderTaskRepository.save(wot);
	}

	@Override
	@Transactional
	public void removeTask(Long id, Long taskId) {
		WorkOrder workOrder = workOrderRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Наряд не найден"));
		WorkOrderTask wot = workOrderTaskRepository.findById(taskId)
				.orElseThrow(() -> new ResourceNotFoundException("Задание Наряда не найдено"));
		
		if (wot.getWorkOrder() != workOrder) {
			throw new ResourceNotFoundException("Задание в Наряде не найдено");
		}
		workOrderTaskRepository.delete(wot);
	}


}
