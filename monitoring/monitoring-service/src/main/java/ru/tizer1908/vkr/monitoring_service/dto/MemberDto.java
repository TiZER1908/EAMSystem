package ru.tizer1908.vkr.monitoring_service.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class MemberDto {
	private String name;
    private String role;    
    private String state;   
    private Long lag;
}
