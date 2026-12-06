package ru.tizer1908.vkr.monitoring_service.mapper;

import ru.tizer1908.vkr.monitoring_service.dto.MonitoringEventDto;
import ru.tizer1908.vkr.monitoring_service.model.MonitoringEvent;

public class MonitoringEventMapper {
	public static MonitoringEventDto toDto(MonitoringEvent event) {
		MonitoringEventDto dto = new MonitoringEventDto();
		dto.setId(event.getId());
		dto.setTimestamp(event.getTimestamp());
		dto.setType(event.getType());
		dto.setMessage(event.getMessage());
		return dto;
	}
}
