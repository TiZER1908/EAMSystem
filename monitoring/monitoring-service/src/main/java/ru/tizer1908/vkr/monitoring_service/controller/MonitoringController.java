package ru.tizer1908.vkr.monitoring_service.controller;

import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;
import ru.tizer1908.vkr.monitoring_service.dto.MonitoringDataDto;
import ru.tizer1908.vkr.monitoring_service.model.enums.UserRole;
import ru.tizer1908.vkr.monitoring_service.service.MonitoringService;

@RestController
@RequestMapping("/api/monitoring")
@RequiredArgsConstructor 
public class MonitoringController {
	
	private final MonitoringService monitoringService;
	
	@GetMapping()
	public MonitoringDataDto getSetupStatus() {
	    return monitoringService.checkSystem();
	}
}
