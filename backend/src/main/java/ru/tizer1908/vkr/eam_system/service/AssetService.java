package ru.tizer1908.vkr.eam_system.service;

import java.util.List;

import org.springframework.data.domain.Page;

import ru.tizer1908.vkr.eam_system.dto.AssetDto;
import ru.tizer1908.vkr.eam_system.dto.filter.AssetFilterDto;
import ru.tizer1908.vkr.eam_system.dto.view.AssetViewDto;

public interface AssetService {
	List<AssetViewDto> getAllAssets();
	Page<AssetViewDto> getAllAssets(AssetFilterDto filter);
	AssetViewDto findById(Long id);
	AssetDto createAsset(AssetDto dto);
	AssetDto updateAsset(Long id, AssetDto dto);
	void deleteAsset(Long id);
	
}
