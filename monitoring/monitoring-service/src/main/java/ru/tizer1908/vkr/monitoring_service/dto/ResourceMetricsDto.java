package ru.tizer1908.vkr.monitoring_service.dto;

import lombok.Data;

@Data
public class ResourceMetricsDto {
	private Double jvmHeapUsedMb;
	private Double jvmHeapMaxMb;
	private Double cpuUsagePercentage;
	private Integer hikariActiveConnections;
	private Integer hikariMaxConnections;
	private Integer hikariPendingConnections;
}
