package ru.tizer1908.vkr.monitoring_service.dto;

import lombok.Data;
import ru.tizer1908.vkr.monitoring_service.model.enums.Health;

@Data
public class AppMetricsDto {
	private Health health;
	private Integer uptimeSeconds;
	private String version;
	private Integer httpRequestsPerSecond;
	private Integer httpAvgResponseTimeMs;
	private Integer errorRatePercentage;
}


