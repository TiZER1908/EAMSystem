package ru.tizer1908.vkr.monitoring_service.service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;

import lombok.RequiredArgsConstructor;
import ru.tizer1908.vkr.monitoring_service.dto.ClusterNodeDto;
import ru.tizer1908.vkr.monitoring_service.dto.ClusterViewDto;
import ru.tizer1908.vkr.monitoring_service.dto.MonitoringEventDto;
import ru.tizer1908.vkr.monitoring_service.model.enums.EventType;
import ru.tizer1908.vkr.monitoring_service.model.enums.NodeState;

@Service
@RequiredArgsConstructor
public class ClusterMonitorTask {
	private final MonitoringService monitoringService;
	
    private final EventService eventService;
    
	private final RestTemplate restTemplate;
	
	@Value("${monitoring.urls.eam-backend}")
    private String backendUrl;
	
	@Value("${monitoring.urls.haproxy-status}")
    private String haproxyStatusUrl;
    
    private ClusterViewDto previousData;
    
    private boolean isSystemDown = true;
    
    private boolean isClusterDown = false;
    
    private boolean isPatroniDown = false;
    
    @Scheduled(fixedRate = 10000)
    public void checkState() {
    	checkBackendAlive();
    	if (!isClusterAlive()) 
    		return;
    	
    	ClusterViewDto dto = getClusterInfo();
    	
    	if (dto == null)
    		return;
    	
    	if (previousData == null) {
    		previousData = dto;
    		return;
    	}
    	
    	checkLeader(dto);
    	checkNode(dto);
    	
    	previousData = dto;
    }
    
    private ClusterViewDto getClusterInfo() {
    	try {
    		ClusterViewDto dto = monitoringService.checkCluster();
    		isPatroniDown = false;
    		return dto;
    	} catch (ResourceAccessException e){
    		if (!isPatroniDown) {
    			eventService.log(EventType.WARNING, 
         		"Не удалось получить данные от Patroni API. Возможна сетевая ошибка");
    		}
    		isPatroniDown = true;
    	}
    	return null;
    }
    
    private void checkBackendAlive() {
    	try {
    		restTemplate.getForEntity(backendUrl + "/actuator/health", String.class);
    		if (isSystemDown) {
    			eventService.log(EventType.INFO, 
                 		"Основной бэкенд EAM успешно запущен и готов к работе");
    		}
    		isSystemDown = false;
    	} catch (ResourceAccessException e) {
    		if (!isSystemDown) {
    			eventService.log(EventType.WARNING, 
             		"Основной бэкенд EAM недоступен (Connection refused)");
    		}
    		isSystemDown = true;
    		
    	} catch (Exception e) {
    		eventService.log(EventType.WARNING, 
             		"Основной бэкенд EAM доступен, но возвращает ошибку");
    	}
    }
    
    private boolean isClusterAlive() {
    	try {
    		restTemplate.getForEntity(haproxyStatusUrl, String.class);
    		if (isClusterDown) {
    			eventService.log(EventType.INFO, 
                 		"Cвязь с балансировщиком HAProxy восстоновлена");
    		}
    		isClusterDown = false;
    		return true;
    	} catch (ResourceAccessException e) {
    		if (!isClusterDown) {
    			eventService.log(EventType.WARNING, 
             		"Потеряна связь с балансировщиком HAProxy");
    		}
    		isClusterDown = true;
    	} 
    	return false;
    }
    
    private boolean checkLastSwitchOver(String previousLeader, String leader) {
    	try {
			MonitoringEventDto event = eventService.findFirstByMessage(
				"Лидера кластера узла переключили с " + previousLeader + " на " + leader);
			LocalDateTime now = LocalDateTime.now();
		    LocalDateTime eventTime = event.getTimestamp();
		    long seconds = Duration.between(eventTime, now).toSeconds();
		    return seconds < 30;
		} catch (Exception e) {
			return false;
		}
    }
    
    private void checkLeader(ClusterViewDto dto) {
    	String leader = dto.getLeader();
    	String previousLeader = previousData.getLeader();
    	if (leader != null) {
    		if (!leader.equals(previousLeader)) {
    			if (!checkLastSwitchOver(previousLeader, leader)) {
    				eventService.log(EventType.CRITICAL, 
             		"Обнаружена смена лидера: " + previousLeader + " -> " + leader );
    			}
    		}
    		else if (leader.isEmpty() || leader.isBlank()) {
    			eventService.log(EventType.CRITICAL, 
                 		"В кластере нет активного лидера! Запись данных невозможна");
    		}
    	}
    	else {
    		eventService.log(EventType.CRITICAL, 
             		"В кластере нет активного лидера! Запись данных невозможна");
    	}
    }
    
    private void checkNode(ClusterViewDto dto) {
    	List<ClusterNodeDto> nodes = dto.getNodes();
    	List<ClusterNodeDto> previousNodes = previousData.getNodes();
    	for (int i = 0; i < nodes.size(); i++) {
    		NodeState state = nodes.get(i).getState();
    		NodeState previousState = previousNodes.get(i).getState();
    		if (state != previousState && state == NodeState.stopped) {
    			eventService.log(EventType.CRITICAL, 
                 		"Узел " + nodes.get(i).getName() + " упал: узел перешел в состояние " + state);
    		}
    		else if (state != previousState && previousState == NodeState.stopped ) {
    			eventService.log(EventType.INFO, 
                 		"Узел " + nodes.get(i).getName() + " восстановлен: узел перешел в состояние " + state);
    		}
    		Double lag = nodes.get(i).getLagMb();
    		if (lag != null) {
    			if (lag > 1) {
	    			eventService.log(EventType.CRITICAL, 
	                 		"Лаг реплики " + nodes.get(i).getName() + " превысил критическое значение (>1 МБ)");
	    		}
    			else if (lag > 0.5) {
    				eventService.log(EventType.WARNING, 
    						"Лаг реплики " + nodes.get(i).getName() + " близок к критическому значению (>0.5 МБ)");
	    		}

    		}
    		
    	}
    }
    
    
}
