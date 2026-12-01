package ru.tizer1908.vkr.eam_system.service.impl;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import ru.tizer1908.vkr.eam_system.dto.SparePartDto;
import ru.tizer1908.vkr.eam_system.dto.filter.SparePartFilterDto;
import ru.tizer1908.vkr.eam_system.dto.view.SparePartViewDto;
import ru.tizer1908.vkr.eam_system.exception.ResourceNotFoundException;
import ru.tizer1908.vkr.eam_system.mapper.SparePartMapper;
import ru.tizer1908.vkr.eam_system.model.SparePart;
import ru.tizer1908.vkr.eam_system.model.SparePartCategory;
import ru.tizer1908.vkr.eam_system.model.Unit;
import ru.tizer1908.vkr.eam_system.model.enums.SparePartStatus;
import ru.tizer1908.vkr.eam_system.repository.SparePartCategoryRepository;
import ru.tizer1908.vkr.eam_system.repository.SparePartRepository;
import ru.tizer1908.vkr.eam_system.repository.UnitRepository;
import ru.tizer1908.vkr.eam_system.service.SparePartService;

@Service 
@RequiredArgsConstructor
public class SparePartServiceImpl implements SparePartService {

	private final SparePartRepository sparePartRepository;
	private final SparePartCategoryRepository sparePartCategoryRepository;
	private final UnitRepository unitRepository;
	
	@Override
	@Transactional(readOnly = true)
	public List<SparePartViewDto> getAllSpareParts() {
		return sparePartRepository.findAllWithDetails().stream()
				.map(SparePartMapper::toViewDto).toList();
	}

	@Override
	@Transactional(readOnly = true)
	public Page<SparePartViewDto> getAllSpareParts(SparePartFilterDto filter) {
		int pageNumber = (filter.getPage() > 0)	? filter.getPage() - 1 : 0;
	    int pageSize = (filter.getSize() > 0) ? filter.getSize() : 20;
	    Pageable pageable = PageRequest.of(pageNumber, pageSize, Sort.by("name").ascending());
	    String search = (filter.getSearch() != null && !filter.getSearch().isBlank())
	            ? filter.getSearch().trim()	: "";
	    Page<SparePart> sparePartViewDtoPage = sparePartRepository.findAllWithFilters(search, filter.getCategoryId(),  pageable);
		return sparePartViewDtoPage.map(SparePartMapper::toViewDto);
	}

	@Override
	@Transactional(readOnly = true)
	public SparePartViewDto findById(Long id) {
		return SparePartMapper.toViewDto(sparePartRepository.findByIdWithDetails(id)
				.orElseThrow(() -> new ResourceNotFoundException("Запчасть не найдена")));
	}

	@Override
	@Transactional
	public SparePartDto createSparePart(SparePartDto dto) {
		SparePart sparePart = new SparePart();
		sparePart.setName(dto.getName());
		sparePart.setArticle(dto.getArticle());
		sparePart.setStockQuantity(dto.getStockQuantity());
		if (dto.getStatus() == null)
			sparePart.setStatus(SparePartStatus.ACTIVE);
		else
			sparePart.setStatus(dto.getStatus());
		
		if (dto.getCategoryId() != null) {
			SparePartCategory category = sparePartCategoryRepository.findById(dto.getCategoryId())
					.orElseThrow(() -> new ResourceNotFoundException("Категория запчасти не найдена"));
			sparePart.setCategory(category);
		}
		else {
			sparePart.setCategory(null);
		}
		
		if (dto.getUnitId() != null) {
			Unit unit = unitRepository.findById(dto.getUnitId())
					.orElseThrow(() -> new ResourceNotFoundException("Единица измерения не найдена"));
			sparePart.setUnit(unit);
		}
		else {
			sparePart.setUnit(null);
		}
		return SparePartMapper.toDto(sparePartRepository.save(sparePart));
	}

	@Override
	@Transactional
	public SparePartDto updateSparePart(Long id, SparePartDto dto) {
		SparePart sparePart = sparePartRepository.findByIdWithDetails(id)
				.orElseThrow(() -> new ResourceNotFoundException("Запчасть не найдена"));
		sparePart.setName(dto.getName());
		sparePart.setArticle(dto.getArticle());
		sparePart.setStockQuantity(dto.getStockQuantity());	
		sparePart.setStatus(dto.getStatus());
		if (dto.getCategoryId() != null) {
			SparePartCategory category = sparePartCategoryRepository.findById(dto.getCategoryId())
					.orElseThrow(() -> new ResourceNotFoundException("Категория запчасти не найдена"));
			sparePart.setCategory(category);
		}
		else {
			sparePart.setCategory(null);
		}
		
		if (dto.getUnitId() != null) {
			Unit unit = unitRepository.findById(dto.getUnitId())
					.orElseThrow(() -> new ResourceNotFoundException("Единица измерения не найдена"));
			sparePart.setUnit(unit);
		}
		else {
			sparePart.setUnit(null);
		}
		return SparePartMapper.toDto(sparePartRepository.save(sparePart));
	}

	@Override
	@Transactional
	public void deleteSparePart(Long id) {
		SparePart sparePart = sparePartRepository.findByIdWithDetails(id)
				.orElseThrow(() -> new ResourceNotFoundException("Запчасть не найдена"));
		sparePartRepository.delete(sparePart);
	}

}
