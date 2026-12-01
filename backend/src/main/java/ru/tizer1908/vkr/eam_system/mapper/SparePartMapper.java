package ru.tizer1908.vkr.eam_system.mapper;

import ru.tizer1908.vkr.eam_system.dto.SparePartDto;
import ru.tizer1908.vkr.eam_system.dto.view.SparePartViewDto;
import ru.tizer1908.vkr.eam_system.model.SparePart;

public class SparePartMapper {
	private static <T extends SparePartDto> T fillSparePart(SparePart sparePart, T dto) {
		dto.setId(sparePart.getId());
		dto.setName(sparePart.getName());
		dto.setArticle(sparePart.getArticle());
		dto.setCategoryId(
				sparePart.getCategory() != null ? sparePart.getCategory().getId() : null);
		dto.setUnitId(
				sparePart.getUnit() != null ? sparePart.getUnit().getId() : null);
		dto.setStockQuantity(sparePart.getStockQuantity());
		dto.setStatus(sparePart.getStatus());
		dto.setCreatedAt(sparePart.getCreatedAt());
		dto.setUpdatedAt(sparePart.getUpdatedAt());
		return dto;
	}
	
	public static SparePartDto toDto(SparePart sparePart) {
		SparePartDto dto = fillSparePart(sparePart, new SparePartDto());
		return dto;
	}
	
	public static SparePartViewDto toViewDto(SparePart sparePart) {
		SparePartViewDto dto = fillSparePart(sparePart, new SparePartViewDto());
		dto.setCategory(
				sparePart.getCategory() != null ? 
					DictionaryMapper.toShortDto(sparePart.getCategory().getId(), 
						sparePart.getCategory().getName())
					: null );
		dto.setUnit(
				sparePart.getUnit() != null ?
					DictionaryMapper.toShortDto(sparePart.getUnit().getId(), 
						sparePart.getUnit().getName(),
						sparePart.getUnit().getShortName())
					: null);
		return dto;
	}
}
