package ru.tizer1908.vkr.monitoring_service.dto;

import lombok.Data;

@Data
public class LoginResponse {
	
	private String token;
	
	public LoginResponse(String token) {
		this.token = token;
	}
}
