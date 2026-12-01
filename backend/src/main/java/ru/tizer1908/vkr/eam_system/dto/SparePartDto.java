package ru.tizer1908.vkr.eam_system.dto;

import java.time.LocalDateTime;

import lombok.Data;
import ru.tizer1908.vkr.eam_system.model.enums.SparePartStatus;

@Data
public class SparePartDto {
	private Long id;
	private String name;
	private String article;
	private Long categoryId;
	private Long unitId;
	private Integer stockQuantity;
	private SparePartStatus status;
	private LocalDateTime createdAt;
	private LocalDateTime updatedAt;
}
