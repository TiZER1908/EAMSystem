package ru.tizer1908.vkr.eam_system.controller;

import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;
import ru.tizer1908.vkr.eam_system.dto.WorkOrderDto;
import ru.tizer1908.vkr.eam_system.dto.WorkOrderSparePartDto;
import ru.tizer1908.vkr.eam_system.dto.WorkOrderTaskDto;
import ru.tizer1908.vkr.eam_system.dto.filter.WorkOrderFilterDto;
import ru.tizer1908.vkr.eam_system.dto.view.WorkOrderDetailViewDto;
import ru.tizer1908.vkr.eam_system.dto.view.WorkOrderViewDto;
import ru.tizer1908.vkr.eam_system.service.WorkOrderService;

@RestController
@RequestMapping("/api/work-orders")
@RequiredArgsConstructor 
public class WorkOrderController {
	
	private final WorkOrderService workOrderService;
	
	@GetMapping
	public Page<WorkOrderViewDto> getWorkOrders(@ModelAttribute WorkOrderFilterDto filter) {
	    return workOrderService.getAllWorkOrders(filter);
	}
	
	@ResponseStatus(HttpStatus.CREATED)
    @PostMapping
    public WorkOrderDto createWorkOrder(@RequestBody WorkOrderDto workOrderDto, 
    		@AuthenticationPrincipal UserDetails userDetails) {
    	return workOrderService.createWorkOrder(workOrderDto, userDetails.getUsername()); 
    }
	
	@GetMapping("/{id}")
	public WorkOrderDetailViewDto getWorkOrderWithDetail(@PathVariable Long id) {
		return workOrderService.findByIdWithDetail(id);
	}
	
	@PutMapping("/{id}")
    public WorkOrderDto updateWorkOrder(@PathVariable Long id, @RequestBody WorkOrderDto workOrderDto) {
        return workOrderService.updateWorkOrder(id, workOrderDto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT) 
    public void deleteWorkOrder(@PathVariable Long id) {
    	workOrderService.deleteWorkOrder(id);
    }
    
    @PutMapping("/{id}/status")
    public WorkOrderDto changeStatus(@PathVariable Long id, @RequestBody WorkOrderDto workOrderDto) {
    	return workOrderService.changeStatus(id, workOrderDto);
    }
    
    @PostMapping("/{id}/tasks")
    public void addTask(@PathVariable Long id, 
    		@RequestBody WorkOrderTaskDto workOrderTaskDto) {
    	workOrderService.addTask(id, workOrderTaskDto);
    }
    
    @PutMapping("/{id}/tasks/{taskId}")
    public void updateTask(@PathVariable Long id, 
    		@PathVariable Long taskId, 
    		@RequestBody WorkOrderTaskDto workOrderTaskDto) {
    	workOrderService.updateTask(id, taskId, workOrderTaskDto);
    }
    
    @PutMapping("/{id}/tasks/{taskId}/complete")
    public void completeTask(@PathVariable Long id, @PathVariable Long taskId) {
    	workOrderService.completeTask(id, taskId);
    }
    
    @PutMapping("/{id}/tasks/{taskId}/cancel")
    public void cancelTask(@PathVariable Long id, @PathVariable Long taskId) {
    	workOrderService.cancelTask(id, taskId);
    }
    
    @PutMapping("/{id}/tasks/{taskId}/toggle")
    public void toggleTask(@PathVariable Long id, @PathVariable Long taskId) {
    	workOrderService.toggleTask(id, taskId);
    }
    
    @DeleteMapping("/{id}/tasks/{taskId}")
    @ResponseStatus(HttpStatus.NO_CONTENT) 
    public void removeTask(@PathVariable Long id, @PathVariable Long taskId) {
    	workOrderService.removeTask(id, taskId);
    }
    
    @PostMapping("/{id}/spare-parts")
    public void addSparePart(@PathVariable Long id, 
    		@RequestBody WorkOrderSparePartDto workOrderSparePartDto) {
    	workOrderService.addSparePart(id, workOrderSparePartDto);
    }
    
    @PutMapping("/{id}/spare-parts/planned/{wospId}")
    public void updateSparePartPlannedQuantity(@PathVariable Long id, 
    		@PathVariable Long wospId, 
    		@RequestBody WorkOrderSparePartDto workOrderSparePartDto) {
    	workOrderService.updateSparePartPlannedQuantity(id, wospId, workOrderSparePartDto);
    }
    
    @PutMapping("/{id}/spare-parts/actual/{wospId}")
    public void updateSparePartActualQuantity(@PathVariable Long id, 
    		@PathVariable Long wospId, 
    		@RequestBody WorkOrderSparePartDto workOrderSparePartDto) {
    	workOrderService.updateSparePartActualQuantity(id, wospId, workOrderSparePartDto);
    }
    
    @DeleteMapping("/{id}/spare-parts/{wospId}")
    @ResponseStatus(HttpStatus.NO_CONTENT) 
    public void removeSparePart(@PathVariable Long id, @PathVariable Long wospId) {
    	workOrderService.removeSparePart(id, wospId);
    }
}
