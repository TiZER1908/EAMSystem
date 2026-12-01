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
import ru.tizer1908.vkr.eam_system.dto.filter.WorkOrderFilterDto;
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
	public WorkOrderViewDto getWorkOrder(@PathVariable Long id) {
		return workOrderService.findById(id);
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
}
