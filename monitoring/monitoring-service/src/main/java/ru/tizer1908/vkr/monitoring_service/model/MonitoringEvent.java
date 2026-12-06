package ru.tizer1908.vkr.monitoring_service.model;

import java.time.LocalDateTime;

import org.hibernate.annotations.CreationTimestamp;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;
import ru.tizer1908.vkr.monitoring_service.model.enums.EventType;

@Entity
@Table(name = "monitoring_events")
@Data
public class MonitoringEvent {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	
	@CreationTimestamp
	@Column(nullable = false)
	private LocalDateTime timestamp;
	
	@Enumerated(EnumType.STRING)
	@Column(nullable = false,length = 20)
	private EventType type;
	
	@Column(columnDefinition = "TEXT", nullable = false)
	private String message;
}
