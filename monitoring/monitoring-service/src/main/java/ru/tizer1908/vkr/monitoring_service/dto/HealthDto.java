package ru.tizer1908.vkr.monitoring_service.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.Data;
import ru.tizer1908.vkr.monitoring_service.model.enums.Health;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class HealthDto {
	private Health status;
}
