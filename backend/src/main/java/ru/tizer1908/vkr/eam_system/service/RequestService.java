package ru.tizer1908.vkr.eam_system.service;

import java.util.List;

import org.springframework.data.domain.Page;

import ru.tizer1908.vkr.eam_system.dto.RequestDto;
import ru.tizer1908.vkr.eam_system.dto.filter.RequestFilterDto;
import ru.tizer1908.vkr.eam_system.dto.view.RequestViewDto;

public interface RequestService {
	List<RequestViewDto> getAllRequests();
	Page<RequestViewDto> getAllRequests(RequestFilterDto filter);
	RequestViewDto findById(Long id);
	RequestDto createRequest(RequestDto dto, String username);
	RequestDto updateRequest(Long id, RequestDto dto);
	void deleteRequest(Long id);
}
