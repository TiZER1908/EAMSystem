package ru.tizer1908.vkr.eam_system.service;

import java.util.List;

import org.springframework.data.domain.Page;

import ru.tizer1908.vkr.eam_system.dto.AssetDto;
import ru.tizer1908.vkr.eam_system.dto.AssetFilterDto;
import ru.tizer1908.vkr.eam_system.dto.AssetViewDto;

public interface AssetService {
	List<AssetViewDto> getAllAssets();
	Page<AssetViewDto> getAssets(AssetFilterDto filter);
	AssetViewDto findById(Long id);
	AssetDto createAsset(AssetDto dto);
	AssetDto updateAsset(Long id, AssetDto dto);
	void deleteAsset(Long id);
	
}
