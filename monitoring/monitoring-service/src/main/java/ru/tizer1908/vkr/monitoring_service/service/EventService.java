package ru.tizer1908.vkr.monitoring_service.service;

import org.springframework.data.domain.Page;

import ru.tizer1908.vkr.monitoring_service.dto.MonitoringEventDto;
import ru.tizer1908.vkr.monitoring_service.dto.filter.EventFilterDto;
import ru.tizer1908.vkr.monitoring_service.model.enums.EventType;


public interface EventService {
	Page<MonitoringEventDto> getAllEvents(EventFilterDto filter);
	MonitoringEventDto log(EventType type, String text);
	MonitoringEventDto findFirstByMessage(String text);
}
