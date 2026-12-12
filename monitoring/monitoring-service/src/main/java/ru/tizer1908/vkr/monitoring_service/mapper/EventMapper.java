package ru.tizer1908.vkr.monitoring_service.mapper;

import ru.tizer1908.vkr.monitoring_service.dto.MonitoringEventDto;
import ru.tizer1908.vkr.monitoring_service.model.Event;

public class EventMapper {
	public static MonitoringEventDto toDto(Event event) {
		MonitoringEventDto dto = new MonitoringEventDto();
		dto.setId(event.getId());
		dto.setTimestamp(event.getTimestamp());
		dto.setType(event.getType());
		dto.setMessage(event.getMessage());
		return dto;
	}
}
