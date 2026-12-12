package ru.tizer1908.vkr.monitoring_service.dto;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class ClusterDto {
	private String scope;
    private List<MemberDto> members;
    private Boolean pause;
}
