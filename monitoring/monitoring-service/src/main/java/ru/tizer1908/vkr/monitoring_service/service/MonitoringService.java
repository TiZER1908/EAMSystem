package ru.tizer1908.vkr.monitoring_service.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Objects;

import lombok.RequiredArgsConstructor;
import ru.tizer1908.vkr.monitoring_service.dto.AppMetricsDto;
import ru.tizer1908.vkr.monitoring_service.dto.ClusterDto;
import ru.tizer1908.vkr.monitoring_service.dto.ClusterViewDto;
import ru.tizer1908.vkr.monitoring_service.dto.MemberDto;
import ru.tizer1908.vkr.monitoring_service.dto.MonitoringDataDto;
import ru.tizer1908.vkr.monitoring_service.dto.ResourceMetricsDto;
import ru.tizer1908.vkr.monitoring_service.mapper.ClusterMapper;
import ru.tizer1908.vkr.monitoring_service.mapper.MonitoringEventMapper;
import ru.tizer1908.vkr.monitoring_service.model.enums.Health;
import ru.tizer1908.vkr.monitoring_service.dto.MonitoringEventDto;
import ru.tizer1908.vkr.monitoring_service.repository.MonitoringEventRepository;

@Service
@RequiredArgsConstructor
public class MonitoringService {
	private final RestTemplate restTemplate = new RestTemplate();
	
	public final MonitoringEventRepository monitoringEventRepository;
	
	@Value("${monitoring.urls.eam-backend}")
    private String eamBackendUrl;

    @Value("${monitoring.urls.patroni-pg1}")
    private String patroniUrl;
    
    @Value("${monitoring.urls.haproxy-status")
    private String haproxyStatusUrl;
    
    public String getHaproxyStatus() {
        try {
            String csv = restTemplate.getForObject(haproxyStatusUrl + "/;csv", String.class);
            String[] lines = csv.split("\n");
            for (String line : lines) {
                if (line.startsWith("#") || line.trim().isEmpty()) continue;
                String[] cols = line.split(",");
                if (cols.length > 17 && "primary".equals(cols[0])) {
                    if ("UP".equals(cols[17])) {
                        return "UP";
                    }
                }
            }
            return "DOWN"; 
            
        } catch (Exception e) {
            return "DOWN"; 
        }
    }
	
	public ClusterViewDto checkClaster() {

			ClusterViewDto dto = new ClusterViewDto();
			ClusterDto cluster = restTemplate.getForObject(patroniUrl + "/cluster", ClusterDto.class);
			System.out.print(cluster);
			var members = cluster.getMembers();
			
			MemberDto leader = members.stream()
					.filter(u -> "leader".equals(u.getRole()))
					.findFirst()
					.orElse(null);
			if (leader == null) {
				return null;
			}
			
			long replicaCount = members.stream()
					.filter(u -> "replica".equals(u.getRole()))
					.count();
			
			double maxLagMB = members.stream()
					.map(MemberDto::getLag)
				    .filter(Objects::nonNull) 
				    .mapToLong(Long::longValue)
				    .max()
				    .orElse(0L);
			
			dto.setLeader(leader.getName());
			dto.setReplicasCount(replicaCount);
			dto.setMaxReplicationLagMb(maxLagMB/1048576);
			dto.setHaproxyStatus(Health.valueOf(getHaproxyStatus()));
			dto.setNodes(members.stream()
					.map(ClusterMapper::toNodeDto)
					.toList());
			System.out.print(dto);
            return dto;

	}
	
	public AppMetricsDto checkAppMetrics() {
		AppMetricsDto metrics = new AppMetricsDto();
		return metrics;
	}
	
	public ResourceMetricsDto checkResourceMetrics() {
		ResourceMetricsDto metrics = new ResourceMetricsDto();
		return metrics;
	}
	
	public MonitoringDataDto checkSystem() {
		MonitoringDataDto data = new MonitoringDataDto();
		data.setClaster(checkClaster());
		data.setApp(checkAppMetrics());
		data.setResources(checkResourceMetrics());
		List<MonitoringEventDto> events = monitoringEventRepository.findAll().stream()
				.map(MonitoringEventMapper::toDto).toList();
		data.setEvents(events);
		return data;
	}
}
