package ru.tizer1908.vkr.monitoring_service.dto;

import java.util.List;

import lombok.Data;
import ru.tizer1908.vkr.monitoring_service.model.enums.Health;

@Data
public class ClusterViewDto {
	private String leader;
	private Long replicasCount;
	private Double maxReplicationLagMb;
	private Health haproxyStatus;
	private List<ClusterNodeDto> nodes;
	private Boolean isPaused;
}
