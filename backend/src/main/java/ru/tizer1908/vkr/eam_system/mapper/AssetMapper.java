package ru.tizer1908.vkr.eam_system.mapper;

import org.springframework.stereotype.Component;

import ru.tizer1908.vkr.eam_system.dto.AssetDto;
import ru.tizer1908.vkr.eam_system.dto.AssetViewDto;
import ru.tizer1908.vkr.eam_system.dto.DictionaryShortDto;
import ru.tizer1908.vkr.eam_system.dto.UserShortDto;
import ru.tizer1908.vkr.eam_system.model.Asset;
import ru.tizer1908.vkr.eam_system.model.User;

@Component
public class AssetMapper {
	
	public AssetDto toDto(Asset asset) {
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
	
	public AssetViewDto toViewDto(Asset asset) {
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

        dto.setAssetType(toDictionaryShort(asset.getAssetType().getId(), asset.getAssetType().getName()));
        dto.setLocation(toDictionaryShort(asset.getLocation().getId(), asset.getLocation().getName()));
        dto.setResponsibleUser(toUserShort(asset.getResponsibleUser()));

        return dto;
    }

    private DictionaryShortDto toDictionaryShort(Long id, String name) {
        DictionaryShortDto dto = new DictionaryShortDto();
        dto.setId(id);
        dto.setName(name);
        return dto;
    }

    private UserShortDto toUserShort(User user) {
        if (user == null) return null;
        UserShortDto dto = new UserShortDto();
        dto.setId(user.getId());
        dto.setLastName(user.getLastName());
        dto.setFirstName(user.getFirstName());
        dto.setMiddleName(user.getMiddleName());
        dto.setRole(user.getRole());
        return dto;
    }
}
