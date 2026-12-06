package ru.tizer1908.vkr.monitoring_service.dto;

import lombok.Data;
import ru.tizer1908.vkr.monitoring_service.model.enums.NodeRole;
import ru.tizer1908.vkr.monitoring_service.model.enums.NodeState;

@Data
public class ClusterNodeDto {
	private String name;
	private NodeRole role;
	private NodeState state;
	private Double lagMb;
}
