package ru.tizer1908.vkr.monitoring_service.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class BuildInfo {
	private String version;
    private String artifact;
    private String group;
}
