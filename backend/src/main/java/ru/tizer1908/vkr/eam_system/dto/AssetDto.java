package ru.tizer1908.vkr.eam_system.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

import lombok.Data;
import ru.tizer1908.vkr.eam_system.model.enums.AssetStatus;

@Data
public class AssetDto {
	private Long id;
	private String inventoryNumber;
	private String name;
	private Long assetTypeId;
	private String model;
	private String serialNumber;
	private LocalDate commissionDate;
	private Long locationId;
	private Long responsibleUserId;
	private AssetStatus status;
	private LocalDateTime createdAt;
	private LocalDateTime updatedAt;
	
}

