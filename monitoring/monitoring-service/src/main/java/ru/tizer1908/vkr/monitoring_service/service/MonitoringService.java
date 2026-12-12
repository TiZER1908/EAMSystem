package ru.tizer1908.vkr.monitoring_service.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Objects;

import lombok.RequiredArgsConstructor;
import ru.tizer1908.vkr.monitoring_service.dto.AppMetricsDto;
import ru.tizer1908.vkr.monitoring_service.dto.ClusterDto;
import ru.tizer1908.vkr.monitoring_service.dto.ClusterViewDto;
import ru.tizer1908.vkr.monitoring_service.dto.HealthDto;
import ru.tizer1908.vkr.monitoring_service.dto.InfoDto;
import ru.tizer1908.vkr.monitoring_service.dto.MemberDto;
import ru.tizer1908.vkr.monitoring_service.dto.MetricsDto;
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
    private String backendUrl;

    @Value("${monitoring.urls.patroni-pg1}")
    private String patroniUrl;
    
    @Value("${monitoring.urls.haproxy-status}")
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
            
        } catch (ResourceAccessException e) {
            return "DOWN"; 
        }
    }
    
	
	public ClusterViewDto checkCluster() {
		ClusterViewDto dto = new ClusterViewDto();
			try {	
			ClusterDto cluster = restTemplate.getForObject(patroniUrl + "/cluster", ClusterDto.class);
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
			dto.setMaxReplicationLagMb(Math.round((maxLagMB/1048576) * 100.0) / 100.0);
			dto.setHaproxyStatus(Health.valueOf(getHaproxyStatus()));
			dto.setNodes(members.stream()
					.map(ClusterMapper::toNodeDto)
					.toList());
			dto.setIsPaused(cluster.getPause() != null ? 
					cluster.getPause() : 
					false );
			
	        return dto;
		} catch (ResourceAccessException e) {
			dto.setHaproxyStatus(Health.valueOf(getHaproxyStatus()));
			return dto; 
        }
	}
	
	public AppMetricsDto checkAppMetrics(HttpEntity<String> entity) {
		AppMetricsDto metrics = new AppMetricsDto();
		try {
			HealthDto health = restTemplate.exchange(
	            backendUrl + "/actuator/health",
	            HttpMethod.GET, null, HealthDto.class
	        ).getBody(); 
			metrics.setHealth(health.getStatus());
			InfoDto info = restTemplate.exchange(
		            backendUrl + "/actuator/info",
		            HttpMethod.GET, entity, InfoDto.class
		        ).getBody();
			
			MetricsDto uptimeSeconds = restTemplate.exchange(
		            backendUrl + "/actuator/metrics/process.uptime",
		            HttpMethod.GET, entity, MetricsDto.class
		        ).getBody();
			
			MetricsDto httpRequests = restTemplate.exchange(
		            backendUrl + "/actuator/metrics/http.server.requests",
		            HttpMethod.GET, entity, MetricsDto.class
		        ).getBody();
			
			Integer seconds = uptimeSeconds.getMeasurements().get(0).getValue().intValue();
			Double count = httpRequests.getMeasurements().get(0).getValue();
			Double totalTime = httpRequests.getMeasurements().get(1).getValue();
			
			metrics.setVersion(info.getBuild().getVersion());
			metrics.setUptimeSeconds(seconds);
			metrics.setHttpRequestsPerSecond(Math.round((count / seconds) * 100.0) / 100.0);
			metrics.setHttpAvgResponseTimeMs(Math.round(((totalTime / count) * 1000) * 100.0) / 100.0);
			
			MetricsDto errorHttpRequests = restTemplate.exchange(
		            backendUrl + "/actuator/metrics/http.server.requests?tag=outcome:CLIENT_ERROR",
		            HttpMethod.GET, entity, MetricsDto.class
		        ).getBody();
			
			Double errorCount = errorHttpRequests.getMeasurements().get(0).getValue();
			
			metrics.setErrorRatePercentage(Math.round(((errorCount / count) * 100) * 100.0) / 100.0);
			return metrics;
		} catch (ResourceAccessException e) {
			metrics.setHealth(Health.DOWN);
	    	metrics.setVersion("N/A");
	    	metrics.setUptimeSeconds(0);
	    	metrics.setHttpRequestsPerSecond(0.0);
	    	metrics.setHttpAvgResponseTimeMs(0.0);
	    	metrics.setErrorRatePercentage(0.0);
			return metrics;
		} catch (HttpStatusCodeException e) {
	    	metrics.setHealth(Health.UP); 
	    	metrics.setVersion("N/A");
	    	metrics.setUptimeSeconds(0);
	    	metrics.setHttpRequestsPerSecond(0.0);
	    	metrics.setHttpAvgResponseTimeMs(0.0);
	    	metrics.setErrorRatePercentage(0.0);
	    	return metrics;
        }
	}
	
	public ResourceMetricsDto checkResourceMetrics(HttpEntity<String> entity) {
		ResourceMetricsDto metrics = new ResourceMetricsDto();
		try {
			MetricsDto jvmHeapUsedMb = restTemplate.exchange(
		            backendUrl + "/actuator/metrics/jvm.memory.used?tag=area:heap",
		            HttpMethod.GET, entity, MetricsDto.class
		        ).getBody();
			
			MetricsDto jvmHeapMaxMb = restTemplate.exchange(
		            backendUrl + "/actuator/metrics/jvm.memory.max?tag=area:heap",
		            HttpMethod.GET, entity, MetricsDto.class
		        ).getBody();
			
			MetricsDto cpuUsagePercentage = restTemplate.exchange(
		            backendUrl + "/actuator/metrics/process.cpu.usage",
		            HttpMethod.GET, entity, MetricsDto.class
		        ).getBody();
			
			MetricsDto hikariActiveConnections = restTemplate.exchange(
		            backendUrl + "/actuator/metrics/hikaricp.connections.active",
		            HttpMethod.GET, entity, MetricsDto.class
		        ).getBody();
			
			MetricsDto hikariMaxConnections = restTemplate.exchange(
		            backendUrl + "/actuator/metrics/hikaricp.connections.max",
		            HttpMethod.GET, entity, MetricsDto.class
		        ).getBody();
			
			MetricsDto hikariPendingConnections = restTemplate.exchange(
		            backendUrl + "/actuator/metrics/hikaricp.connections.pending",
		            HttpMethod.GET, entity, MetricsDto.class
		        ).getBody();
			
			Double usedMb = jvmHeapUsedMb.getMeasurements().get(0).getValue();
			Double maxMb = jvmHeapMaxMb.getMeasurements().get(0).getValue();
			Double cpuUsage = cpuUsagePercentage.getMeasurements().get(0).getValue();
			Integer activeConnections = hikariActiveConnections.getMeasurements().get(0).getValue().intValue();
			Integer maxConnections = hikariMaxConnections.getMeasurements().get(0).getValue().intValue();
			Integer pendingConnections = hikariPendingConnections.getMeasurements().get(0).getValue().intValue();
					
			metrics.setJvmHeapUsedMb(Math.round((usedMb / 1048576) * 100.0) / 100.0);
			metrics.setJvmHeapMaxMb(Math.round((maxMb / 1048576) * 100.0) / 100.0);
			metrics.setCpuUsagePercentage(Math.round((cpuUsage * 100) * 100.0) / 100.0);
			metrics.setHikariActiveConnections(activeConnections);
			metrics.setHikariMaxConnections(maxConnections);
			metrics.setHikariPendingConnections(pendingConnections);
			return metrics;
		} catch (ResourceAccessException e) {
			metrics.setJvmHeapUsedMb(0.0);
			metrics.setJvmHeapMaxMb(0.0);
			metrics.setCpuUsagePercentage(0.0);
			metrics.setHikariActiveConnections(0);
			metrics.setHikariMaxConnections(0);
			metrics.setHikariPendingConnections(0);
	    	return metrics;
		} catch (HttpStatusCodeException e) {
			metrics.setJvmHeapUsedMb(0.0);
			metrics.setJvmHeapMaxMb(0.0);
			metrics.setCpuUsagePercentage(0.0);
			metrics.setHikariActiveConnections(0);
			metrics.setHikariMaxConnections(0);
			metrics.setHikariPendingConnections(0);
	    	return metrics;
        }
	}
	
	public MonitoringDataDto checkSystem(String userToken) {
		HttpHeaders headers = new HttpHeaders();
		headers.setBearerAuth(userToken); 
	    HttpEntity<String> entity = new HttpEntity<>(headers);
	    
		MonitoringDataDto data = new MonitoringDataDto();
		data.setCluster(checkCluster());
		data.setApp(checkAppMetrics(entity));
		data.setResources(checkResourceMetrics(entity));
		List<MonitoringEventDto> events = monitoringEventRepository.findAll().stream()
				.map(MonitoringEventMapper::toDto).toList();
		data.setEvents(events);
		return data;
	}
}
