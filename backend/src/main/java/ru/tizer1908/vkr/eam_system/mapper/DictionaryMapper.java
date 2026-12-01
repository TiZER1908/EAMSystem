package ru.tizer1908.vkr.eam_system.mapper;

import ru.tizer1908.vkr.eam_system.dto.shorts.DictionaryShortDto;

public class DictionaryMapper {
	public static DictionaryShortDto toShortDto(Long id, String name) {
        DictionaryShortDto dto = new DictionaryShortDto();
        dto.setId(id);
        dto.setName(name);
        return dto;
    }
	
	public static DictionaryShortDto toShortDto(Long id, String name, String shortName) {
        DictionaryShortDto dto = new DictionaryShortDto();
        dto.setId(id);
        dto.setName(name);
        dto.setShortName(shortName);
        return dto;
    }
}
