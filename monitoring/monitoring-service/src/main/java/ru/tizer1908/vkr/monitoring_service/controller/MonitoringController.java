package ru.tizer1908.vkr.monitoring_service.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;
import ru.tizer1908.vkr.monitoring_service.dto.HealthDto;
import ru.tizer1908.vkr.monitoring_service.dto.MonitoringDataDto;
import ru.tizer1908.vkr.monitoring_service.service.MonitoringService;

@RestController
@RequestMapping("/api/monitoring")
@RequiredArgsConstructor 
public class MonitoringController {
	
	private final MonitoringService monitoringService;
	
	@GetMapping("/data")
	public MonitoringDataDto getSetupStatus(
			@RequestHeader(value = "Authorization", required = false) String authHeader) {
		String userToken = null;
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            userToken = authHeader.substring(7); 
        }
	    return monitoringService.checkSystem(userToken);
	}
	
	@GetMapping("/health/eam")
	public HealthDto getHealthEAM() {
		return monitoringService.getHealthEAM();
	}
}
