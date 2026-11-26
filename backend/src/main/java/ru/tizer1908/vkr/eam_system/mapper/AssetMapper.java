package ru.tizer1908.vkr.eam_system.mapper;

import ru.tizer1908.vkr.eam_system.dto.AssetDto;
import ru.tizer1908.vkr.eam_system.dto.shorts.AssetShortDto;
import ru.tizer1908.vkr.eam_system.dto.view.AssetViewDto;
import ru.tizer1908.vkr.eam_system.model.Asset;

public class AssetMapper {
	
	public static AssetDto toDto(Asset asset) {
        AssetDto dto = new AssetDto();
        dto.setId(asset.getId());
        dto.setInventoryNumber(asset.getInventoryNumber());
        dto.setName(asset.getName());
        dto.setAssetTypeId(asset.getAssetType().getId());
        dto.setModel(asset.getModel());
        dto.setSerialNumber(asset.getSerialNumber());
        dto.setCommissionDate(asset.getCommissionDate());
        dto.setLocationId(asset.getLocation().getId());
        dto.setResponsibleUserId(
        		asset.getResponsibleUser() != null ? asset.getResponsibleUser().getId() : null);
        dto.setStatus(asset.getStatus());
        dto.setCreatedAt(asset.getCreatedAt());
        dto.setUpdatedAt(asset.getUpdatedAt());
        return dto;
    }
	
	public static AssetViewDto toViewDto(Asset asset) {
        AssetViewDto dto = new AssetViewDto();

        dto.setId(asset.getId());
        dto.setInventoryNumber(asset.getInventoryNumber());
        dto.setName(asset.getName());
        dto.setAssetTypeId(asset.getAssetType().getId());
        dto.setModel(asset.getModel());
        dto.setSerialNumber(asset.getSerialNumber());
        dto.setCommissionDate(asset.getCommissionDate());
        dto.setLocationId(asset.getLocation().getId());
        dto.setResponsibleUserId(
        		asset.getResponsibleUser() != null ? asset.getResponsibleUser().getId() : null);
        dto.setStatus(asset.getStatus());
        dto.setCreatedAt(asset.getCreatedAt());
        dto.setUpdatedAt(asset.getUpdatedAt());

        dto.setAssetType(DictionaryMapper.toShortDto(asset.getAssetType().getId(), asset.getAssetType().getName()));
        dto.setLocation(DictionaryMapper.toShortDto(asset.getLocation().getId(), asset.getLocation().getName()));
        dto.setResponsibleUser(UserMapper.toShortDto(asset.getResponsibleUser()));

        return dto;
    }
	
	public static AssetShortDto toShortDto(Asset asset) {
		if (asset == null) return null;
		AssetShortDto dto = new AssetShortDto();
		dto.setId(asset.getId());
		dto.setInventoryNumber(asset.getInventoryNumber());
		dto.setName(asset.getName());
		return dto;
	}


}
