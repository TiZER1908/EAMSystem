package ru.tizer1908.vkr.monitoring_service.dto;

import lombok.Data;

@Data
public class MonitoringDataDto {
	private ClusterViewDto cluster;
	private AppMetricsDto app;
	private ResourceMetricsDto resources;
}
