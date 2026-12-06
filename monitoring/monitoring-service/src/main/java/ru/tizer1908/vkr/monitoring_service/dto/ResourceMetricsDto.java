package ru.tizer1908.vkr.monitoring_service.dto;

import lombok.Data;

@Data
public class ResourceMetricsDto {
	private Integer jvmHeapUsedMb;
	private Integer jvmHeapMaxMb;
	private Integer cpuUsagePercentage;
	private Integer hikariActiveConnections;
	private Integer hikariMaxConnections;
	private Integer hikariPendingConnections;
}
