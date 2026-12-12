package ru.tizer1908.vkr.monitoring_service.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class MemberDto {
	private String name;
    private String role;    
    private String state;   
    private String lag;
    
    public Long getLagAsLong() {
        if (lag == null || "unknown".equalsIgnoreCase(lag)) {
            return 0L; 
        }
        try {
            return Long.parseLong(lag);
        } catch (NumberFormatException e) {
            return 0L;
        }
    }
}
