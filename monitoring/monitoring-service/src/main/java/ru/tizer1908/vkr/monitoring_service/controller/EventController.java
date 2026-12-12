package ru.tizer1908.vkr.monitoring_service.controller;

import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;
import ru.tizer1908.vkr.monitoring_service.dto.MonitoringEventDto;
import ru.tizer1908.vkr.monitoring_service.dto.filter.EventFilterDto;
import ru.tizer1908.vkr.monitoring_service.service.EventService;

@RestController
@RequestMapping("/api/monitoring/events")
@RequiredArgsConstructor 
public class EventController {
	
	private final EventService eventService;
	
	@GetMapping()
	public Page<MonitoringEventDto> getEvents(@ModelAttribute EventFilterDto filter) {
	    return eventService.getAllEvents(filter);
	}
}
