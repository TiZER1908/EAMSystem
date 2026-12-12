package ru.tizer1908.vkr.monitoring_service.dto.filter;

import lombok.Data;

@Data
public class EventFilterDto {
	private String search;
    private String type;
    private Integer page = 1;
    private Integer size = 10;
}
