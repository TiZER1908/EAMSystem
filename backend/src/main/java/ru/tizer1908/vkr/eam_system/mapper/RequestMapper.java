package ru.tizer1908.vkr.eam_system.mapper;

import org.springframework.stereotype.Component;

import ru.tizer1908.vkr.eam_system.dto.RequestDto;
import ru.tizer1908.vkr.eam_system.dto.view.RequestViewDto;
import ru.tizer1908.vkr.eam_system.model.Request;

@Component
public class RequestMapper {
	public static RequestDto toDto(Request request) {
		RequestDto dto = new RequestDto();
		dto.setId(request.getId());
		dto.setAssetId(request.getAsset().getId());
		dto.setAuthorId(request.getAuthor().getId());
		dto.setDescription(request.getDescription());
		dto.setPriority(request.getPriority());
		dto.setStatus(request.getStatus());
		dto.setRejectionReason(request.getRejectionReason());
		dto.setCreatedAt(request.getCreatedAt());
		dto.setUpdatedAt(request.getUpdatedAt());
		return dto;
	}
	
	public static RequestViewDto toViewDto(Request request) {
		RequestViewDto dto = new RequestViewDto();
		dto.setId(request.getId());
		dto.setAssetId(request.getAsset().getId());
		dto.setAuthorId(request.getAuthor().getId());
		dto.setDescription(request.getDescription());
		dto.setPriority(request.getPriority());
		dto.setStatus(request.getStatus());
		dto.setRejectionReason(request.getRejectionReason());
		dto.setCreatedAt(request.getCreatedAt());
		dto.setUpdatedAt(request.getUpdatedAt());
		
		dto.setAsset(AssetMapper.toShortDto(request.getAsset()));
		dto.setAuthor(UserMapper.toShortDto(request.getAuthor()));
		
		return dto;
	}
}
