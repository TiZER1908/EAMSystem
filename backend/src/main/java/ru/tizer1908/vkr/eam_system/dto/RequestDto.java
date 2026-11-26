package ru.tizer1908.vkr.eam_system.dto;

import java.time.LocalDateTime;

import lombok.Data;
import ru.tizer1908.vkr.eam_system.model.enums.RequestPriority;
import ru.tizer1908.vkr.eam_system.model.enums.RequestStatus;

@Data
public class RequestDto {
	private Long id;
	private Long assetId;
	private Long authorId;
	private String description;
	private RequestPriority priority;
	private RequestStatus status;
	private String rejectionReason;
	private LocalDateTime createdAt;
	private LocalDateTime updatedAt;
}


