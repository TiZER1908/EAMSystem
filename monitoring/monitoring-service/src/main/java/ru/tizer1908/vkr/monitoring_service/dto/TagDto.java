package ru.tizer1908.vkr.monitoring_service.dto;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class TagDto {
	private String tag;
	private List<String> values;
}
