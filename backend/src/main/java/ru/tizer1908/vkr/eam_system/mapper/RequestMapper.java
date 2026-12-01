package ru.tizer1908.vkr.eam_system.mapper;

import org.springframework.stereotype.Component;

import ru.tizer1908.vkr.eam_system.dto.RequestDto;
import ru.tizer1908.vkr.eam_system.dto.shorts.RequestShortDto;
import ru.tizer1908.vkr.eam_system.dto.view.RequestViewDto;
import ru.tizer1908.vkr.eam_system.model.Request;

@Component
public class RequestMapper {
	private static <T extends RequestDto> T fillRequest(Request request, T dto) {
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
	
	public static RequestDto toDto(Request request) {
		RequestDto dto = fillRequest(request, new RequestDto());
		return dto;
	}
	
	public static RequestViewDto toViewDto(Request request) {
		RequestViewDto dto = fillRequest(request, new RequestViewDto());
		dto.setAsset(AssetMapper.toShortDto(request.getAsset()));
		dto.setAuthor(UserMapper.toShortDto(request.getAuthor()));
		return dto;
	}
	
	public static RequestShortDto toShortDto(Request request) {
		if (request == null) return null;
		RequestShortDto dto = new RequestShortDto();
		dto.setId(request.getId());
		dto.setStatus(request.getStatus());
		return dto;
	}
}
