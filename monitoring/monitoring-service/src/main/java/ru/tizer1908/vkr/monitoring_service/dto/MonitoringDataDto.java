package ru.tizer1908.vkr.monitoring_service.dto;

import java.util.List;

import lombok.Data;

@Data
public class MonitoringDataDto {
	private ClusterViewDto claster;
	private AppMetricsDto app;
	private ResourceMetricsDto resources;
	private List<MonitoringEventDto> events;
}
