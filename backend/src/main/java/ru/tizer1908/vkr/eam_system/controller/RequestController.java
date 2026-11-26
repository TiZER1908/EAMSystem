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
import ru.tizer1908.vkr.eam_system.dto.AssetDto;
import ru.tizer1908.vkr.eam_system.dto.RequestDto;
import ru.tizer1908.vkr.eam_system.dto.filter.RequestFilterDto;
import ru.tizer1908.vkr.eam_system.dto.view.AssetViewDto;
import ru.tizer1908.vkr.eam_system.dto.view.RequestViewDto;
import ru.tizer1908.vkr.eam_system.service.RequestService;

@RestController
@RequestMapping("/api/requests")
@RequiredArgsConstructor 
public class RequestController {
	
	private final RequestService requestService;
	
	@GetMapping
	public Page<RequestViewDto> getRequests(@ModelAttribute RequestFilterDto filter) {
	    return requestService.getAllRequests(filter);
	}
	
	@ResponseStatus(HttpStatus.CREATED)
    @PostMapping()
    public RequestDto createRequest(@RequestBody RequestDto assetDto, 
    		@AuthenticationPrincipal UserDetails userDetails) {
    	return requestService.createRequest(assetDto, userDetails.getUsername()); 
    }
	
	@GetMapping("/{id}")
	public RequestViewDto getRequest(@PathVariable Long id) {
		return requestService.findById(id);
	}
	
	@PutMapping("/{id}")
    public RequestDto updateAsset(@PathVariable Long id, @RequestBody RequestDto assetDto) {
        return requestService.updateRequest(id, assetDto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT) 
    public void deleteRequest(@PathVariable Long id) {
    	requestService.deleteRequest(id);
    }
}
