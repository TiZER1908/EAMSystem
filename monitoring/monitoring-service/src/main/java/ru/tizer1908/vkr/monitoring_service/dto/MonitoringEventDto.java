package ru.tizer1908.vkr.monitoring_service.dto;

import java.time.LocalDateTime;

import lombok.Data;
import ru.tizer1908.vkr.monitoring_service.model.enums.EventType;

@Data
public class MonitoringEventDto {
	private Long id;
	private LocalDateTime timestamp;
	private EventType type;
	private String message;
}
