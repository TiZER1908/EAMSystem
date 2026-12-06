package ru.tizer1908.vkr.monitoring_service.mapper;

import ru.tizer1908.vkr.monitoring_service.dto.ClusterNodeDto;
import ru.tizer1908.vkr.monitoring_service.dto.MemberDto;
import ru.tizer1908.vkr.monitoring_service.model.enums.NodeRole;
import ru.tizer1908.vkr.monitoring_service.model.enums.NodeState;

public class ClusterMapper {
	public static ClusterNodeDto toNodeDto(MemberDto member) {
		ClusterNodeDto node = new ClusterNodeDto();
		String role = member.getRole();
		Double lag = member.getLag() != null ? (double) member.getLag() : null;
		node.setName(member.getName());
		node.setRole(NodeRole.valueOf(role.substring(0, 1).toUpperCase() + role.substring(1)));
		node.setState(NodeState.valueOf(member.getState()));
		node.setLagMb(lag != null ? lag/1048576 : null);
		return node;
	}
}
