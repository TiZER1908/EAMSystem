package ru.tizer1908.vkr.eam_system.service;

import java.util.List;

import org.springframework.data.domain.Page;

import ru.tizer1908.vkr.eam_system.dto.SparePartDto;
import ru.tizer1908.vkr.eam_system.dto.filter.SparePartFilterDto;
import ru.tizer1908.vkr.eam_system.dto.view.SparePartViewDto;

public interface SparePartService {
	List<SparePartViewDto> getAllSpareParts();
	Page<SparePartViewDto> getAllSpareParts(SparePartFilterDto filter);
	SparePartViewDto findById(Long id);
	SparePartDto createSparePart(SparePartDto dto);
	SparePartDto updateSparePart(Long id, SparePartDto dto);
	void deleteSparePart(Long id);
}
