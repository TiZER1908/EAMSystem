package ru.tizer1908.vkr.monitoring_service.dto;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class MetricsDto {
	private String name;
	private String baseUnit;
	private String description;
	private List<MeasurementDto> measurements;
	private List<TagDto> availableTags;
}


