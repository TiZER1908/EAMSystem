package ru.tizer1908.vkr.eam_system.service.impl;

import java.util.List;

import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import ru.tizer1908.vkr.eam_system.dto.AssetDto;
import ru.tizer1908.vkr.eam_system.dto.filter.AssetFilterDto;
import ru.tizer1908.vkr.eam_system.dto.view.AssetViewDto;
import ru.tizer1908.vkr.eam_system.exception.ResourceNotFoundException;
import ru.tizer1908.vkr.eam_system.exception.ValidationException;
import ru.tizer1908.vkr.eam_system.mapper.AssetMapper;
import ru.tizer1908.vkr.eam_system.model.Asset;
import ru.tizer1908.vkr.eam_system.model.AssetType;
import ru.tizer1908.vkr.eam_system.model.Location;
import ru.tizer1908.vkr.eam_system.model.User;
import ru.tizer1908.vkr.eam_system.model.enums.AssetStatus;
import ru.tizer1908.vkr.eam_system.repository.AssetRepository;
import ru.tizer1908.vkr.eam_system.repository.AssetTypeRepository;
import ru.tizer1908.vkr.eam_system.repository.LocationRepository;
import ru.tizer1908.vkr.eam_system.repository.UserRepository;
import ru.tizer1908.vkr.eam_system.service.AssetService;

@Service 
@RequiredArgsConstructor
public class AssetServiceImpl implements AssetService{

	private final AssetRepository assetRepository;
	private final LocationRepository locationRepository;
	private final AssetTypeRepository assetTypeRepository;
	private final UserRepository userRepository;
	
	@Override
	@Transactional(readOnly = true)
	public List<AssetViewDto> getAllAssets() {
		return assetRepository.findAllWithDetails().stream()
				.map(AssetMapper::toViewDto).toList();
	}
	
	@Override
	@Transactional(readOnly = true)
	public Page<AssetViewDto> getAllAssets(AssetFilterDto filter) {
		int pageNumber = (filter.getPage() > 0)	? filter.getPage() - 1 : 0;
	    int pageSize = (filter.getSize() > 0) ? filter.getSize() : 20;
	    Pageable pageable = PageRequest.of(pageNumber, pageSize, Sort.by("name").ascending());
	    AssetStatus status = null;
	    if (filter.getStatus() != null && !"ALL".equalsIgnoreCase(filter.getStatus())) {
	        try {
	            status = AssetStatus.valueOf(filter.getStatus());
	        } catch (IllegalArgumentException e) {
	            throw new ValidationException("Недопустимый статус: " + filter.getStatus());
	        }
	    }
	    String search = (filter.getSearch() != null && !filter.getSearch().isBlank())
	            ? filter.getSearch().trim()	: "";
	    Page<Asset> assetsPage = assetRepository.findAllWithFilters(search, status, filter.getResponsibleUserId(), pageable);
	    
		return assetsPage.map(AssetMapper::toViewDto);
	}


	@Override
	@Transactional(readOnly = true)
	public AssetViewDto findById(Long id) {
		return AssetMapper.toViewDto(assetRepository.findByIdWithDetails(id)
				.orElseThrow(() -> new ResourceNotFoundException("Актив не найден")));
	}

	@Override
	@Transactional
	public AssetDto createAsset(AssetDto dto) {
		Asset asset = new Asset();
		asset.setInventoryNumber(dto.getInventoryNumber());
		asset.setName(dto.getName());
		asset.setModel(dto.getModel());
		asset.setSerialNumber(dto.getSerialNumber());
		asset.setCommissionDate(dto.getCommissionDate());
		asset.setStatus(dto.getStatus());
		
		if (dto.getAssetTypeId() != null) {
			AssetType assetType = assetTypeRepository.findById(dto.getAssetTypeId())
					.orElseThrow(() -> new ResourceNotFoundException("Тип Актива не найден"));
			asset.setAssetType(assetType);
		}
		else {
			throw new ValidationException("assetTypeId обязателен");
		}
		
		if (dto.getLocationId() != null) {
			Location location = locationRepository.findById(dto.getLocationId())
					.orElseThrow(() -> new ResourceNotFoundException("Локация не найдена"));
			asset.setLocation(location);
		}
		else{
			throw new ValidationException("locationId обязателен");
		}
		
		if (dto.getResponsibleUserId() != null) {
			User user = userRepository.findById(dto.getResponsibleUserId())
					.orElseThrow(() -> new ResourceNotFoundException("Пользователь не найден"));
			asset.setResponsibleUser(user);
		}
		else {
			asset.setResponsibleUser(null);
		}
		return AssetMapper.toDto(assetRepository.save(asset));
	}

	@Override
	@Transactional
	public AssetDto updateAsset(Long id, AssetDto dto) {
		Asset asset = assetRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Актив не найден"));
		asset.setInventoryNumber(dto.getInventoryNumber());
		asset.setName(dto.getName());
		asset.setModel(dto.getModel());
		asset.setSerialNumber(dto.getSerialNumber());
		asset.setCommissionDate(dto.getCommissionDate());
		asset.setStatus(dto.getStatus());
		
		if (dto.getAssetTypeId() != null) {
			AssetType assetType = assetTypeRepository.findById(dto.getAssetTypeId())
					.orElseThrow(() -> new ResourceNotFoundException("Тип Актива не найден"));
			asset.setAssetType(assetType);
		}
		else {
			throw new ValidationException("assetTypeId обязателен");
		}

		if (dto.getLocationId() != null) {
			Location location = locationRepository.findById(dto.getLocationId())
					.orElseThrow(() -> new ResourceNotFoundException("Локация не найдена"));
			asset.setLocation(location);
		}
		else{
			throw new ValidationException("locationId обязателен");
		}

		if (dto.getResponsibleUserId() != null) {
			User user = userRepository.findById(dto.getResponsibleUserId())
					.orElseThrow(() -> new ResourceNotFoundException("Пользователь не найден"));
			asset.setResponsibleUser(user);
		}
		else {
			asset.setResponsibleUser(null);
		}
		return AssetMapper.toDto(assetRepository.save(asset));
	}

	@Override
	@Transactional
	public void deleteAsset(Long id) {
		Asset asset = assetRepository.findById(id)
	            .orElseThrow(() -> new ResourceNotFoundException("Актив не найден"));
		assetRepository.delete(asset);
	}


}
