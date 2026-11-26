package ru.tizer1908.vkr.eam_system.service.impl;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import ru.tizer1908.vkr.eam_system.dto.RequestDto;
import ru.tizer1908.vkr.eam_system.dto.filter.RequestFilterDto;
import ru.tizer1908.vkr.eam_system.dto.view.RequestViewDto;
import ru.tizer1908.vkr.eam_system.exception.ResourceNotFoundException;
import ru.tizer1908.vkr.eam_system.exception.ValidationException;
import ru.tizer1908.vkr.eam_system.mapper.RequestMapper;
import ru.tizer1908.vkr.eam_system.model.Asset;
import ru.tizer1908.vkr.eam_system.model.Request;
import ru.tizer1908.vkr.eam_system.model.User;
import ru.tizer1908.vkr.eam_system.model.enums.RequestPriority;
import ru.tizer1908.vkr.eam_system.model.enums.RequestStatus;
import ru.tizer1908.vkr.eam_system.repository.RequestRepository;
import ru.tizer1908.vkr.eam_system.repository.AssetRepository;
import ru.tizer1908.vkr.eam_system.repository.UserRepository;
import ru.tizer1908.vkr.eam_system.service.RequestService;

@Service 
@RequiredArgsConstructor
public class RequestServiceImpl implements RequestService {
	
	private final RequestRepository requestRepository;
	private final AssetRepository assetRepository;
	private final UserRepository userRepository;
	
	@Override
	@Transactional(readOnly = true)
	public List<RequestViewDto> getAllRequests() {
		return requestRepository.findAllWithDetails().stream()
				.map(RequestMapper::toViewDto).toList();
	}

	@Override
	@Transactional(readOnly = true)
	public Page<RequestViewDto> getAllRequests(RequestFilterDto filter) {
		int pageNumber = (filter.getPage() > 0)	? filter.getPage() - 1 : 0;
	    int pageSize = (filter.getSize() > 0) ? filter.getSize() : 20;
	    Pageable pageable = PageRequest.of(pageNumber, pageSize, Sort.by("createdAt").descending());
	    RequestStatus status = null;
	    if (filter.getStatus() != null && !"ALL".equalsIgnoreCase(filter.getStatus())) {
	        try {
	            status = RequestStatus.valueOf(filter.getStatus());
	        } catch (IllegalArgumentException e) {
	            throw new ValidationException("Недопустимый статус: " + filter.getStatus());
	        }
	    }
	    RequestPriority priority = null;
	    if (filter.getPriority() != null && !"ALL".equalsIgnoreCase(filter.getPriority())) {
	        try {
	        	priority = RequestPriority.valueOf(filter.getPriority());
	        } catch (IllegalArgumentException e) {
	            throw new ValidationException("Недопустимый приоритет: " + filter.getPriority());
	        }
	    }
	    String search = (filter.getSearch() != null && !filter.getSearch().isBlank())
	            ? filter.getSearch().trim()	: "";
	    
	    Page<Request> requestPage = requestRepository.findAllWithFilters(search, status, priority, filter.getAuthorId(),  pageable);
		return requestPage.map(RequestMapper::toViewDto);
	}

	@Override
	@Transactional(readOnly = true)
	public RequestViewDto findById(Long id) {
		return RequestMapper.toViewDto(requestRepository.findByIdWithDetails(id)
				.orElseThrow(() -> new ResourceNotFoundException("Заявка не найдена")));
	}

	@Override
	@Transactional
	public RequestDto createRequest(RequestDto dto, String username) {
		Request request = new Request();
		request.setDescription(dto.getDescription());
		request.setPriority(dto.getPriority());
		request.setStatus(RequestStatus.NEW);
		
		if (dto.getAssetId() != null) {
			Asset asset = assetRepository.findById(dto.getAssetId())
					.orElseThrow(() -> new ResourceNotFoundException("Актив не найден"));
			request.setAsset(asset);
		}
		else {
			throw new ValidationException("assetId обязателен");
		}
		
		User author = userRepository.findByUsername(username)
				.orElseThrow(() -> new ResourceNotFoundException("Пользователь не найден"));
		request.setAuthor(author);
		
		return RequestMapper.toDto(requestRepository.save(request));
	}

	@Override
	@Transactional
	public RequestDto updateRequest(Long id, RequestDto dto) {
		Request request = requestRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Заявка не найдена"));
		request.setDescription(dto.getDescription());
		request.setPriority(dto.getPriority());
		request.setStatus(dto.getStatus());
		request.setRejectionReason(dto.getRejectionReason());
		
		if (dto.getAssetId() != null) {
			Asset asset = assetRepository.findById(dto.getAssetId())
					.orElseThrow(() -> new ResourceNotFoundException("Актив не найден"));
			request.setAsset(asset);
		}
		else {
			throw new ValidationException("assetId обязателен");
		}
		return RequestMapper.toDto(requestRepository.save(request));
	}

	@Override
	@Transactional
	public void deleteRequest(Long id) {
		Request request = requestRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Заявка не найдена"));
		requestRepository.delete(request);
	}
}
