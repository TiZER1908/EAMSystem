package ru.tizer1908.vkr.monitoring_service.service;

import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import lombok.RequiredArgsConstructor;
import ru.tizer1908.vkr.monitoring_service.exception.ValidationException;
import ru.tizer1908.vkr.monitoring_service.model.enums.EventType;
import tools.jackson.databind.ObjectMapper;

@Service
@RequiredArgsConstructor
public class CorrectionService {
	@Value("${monitoring.urls.eam-backend}")
    private String backendUrl;

    @Value("${monitoring.urls.patroni-pg1}")
    private String patroniPg1Url;
    
    @Value("${monitoring.urls.patroni-pg2}")
    private String patroniPg2Url;
    
    @Value("${monitoring.urls.patroni-pg3}")
    private String patroniPg3Url;
    
    @Value("${monitoring.urls.haproxy-status}")
    private String haproxyStatusUrl;
    
    private final MonitoringService monitoringService;
    private final EventService eventService;
    
    private final RestTemplate restTemplate;
    
    private final ObjectMapper objectMapper = new ObjectMapper();
    
    private String getNodeUrl(String node, String url) {
    	String result;
    	if (node.equals("pg1")) {
    		result = patroniPg1Url + url;
		}
		else if (node.equals("pg2")) {
			result = patroniPg2Url + url;			
		}
		else if (node.equals("pg3")) {
			result = patroniPg3Url + url;
		}
		else {
			throw new ValidationException("Узла " + node + " не существует");
		}
    	return result;
    }
	
	public void switchover(String targetNode) {
		var cluster = monitoringService.checkCluster();
		String currentLeader = cluster.getLeader();
		
		if (currentLeader.equals(targetNode)) {
			throw new ValidationException("Этот узел уже является лидером");
		}
		
		String url = getNodeUrl(currentLeader, "/switchover");
		String jsonBody = objectMapper.writeValueAsString(
				Map.of("leader", currentLeader, "candidate", targetNode));
		try {
            restTemplate.postForEntity(url, jsonBody, String.class);
            eventService.log(EventType.WARNING, 
            		"Лидера кластера узла переключили с " + currentLeader + " на " + targetNode);
        } catch (Exception e) {
            throw new RuntimeException("Ошибка при переключении: " + e.getMessage());
        }
	}
	
	public void restartNode(String targetNode) {
		String url = getNodeUrl(targetNode, "/restart");
		try {
            restTemplate.postForEntity(url, null, String.class);
            eventService.log(EventType.INFO, 
            		"Узел " + targetNode + " в кластере был перезапущен");
        } catch (Exception e) {
            throw new RuntimeException("Ошибка при перезапуске узла: " + e.getMessage());
        }
	}
	
	public void pausePatroni(boolean pause) {
		var cluster = monitoringService.checkCluster();
		String currentLeader = cluster.getLeader();
		String url = getNodeUrl(currentLeader, "/config");
		String jsonBody = objectMapper.writeValueAsString(
				Map.of("pause", pause));
		try {
            restTemplate.patchForObject(url, jsonBody, String.class);
            if (pause) {
            	eventService.log(EventType.WARNING, 
                		"Кластер поставлен на паузу. Автоматическое переключение при сбоях отключено");
            } else {
            	eventService.log(EventType.INFO, 
                		"Кластер возобновил работу. Автоматическое переключение активно");
            }
        } catch (Exception e) {
            throw new RuntimeException("Ошибка при паузе Patroni: " + e.getMessage());
        }
	}
	
	public void failover(String targetNode) {
		String url =  getNodeUrl(targetNode, "/failover");
		Map<String, String> body = Map.of("candidate", targetNode);
		try {
            restTemplate.postForEntity(url, body, String.class);
            eventService.log(EventType.WARNING, 
            		"Лидера кластера узла принудительно переключили на " + targetNode);
        } catch (Exception e) {
        	throw new RuntimeException("Ошибка при переключении: " + e.getMessage());
        }
	}
}
