package ru.tizer1908.vkr.eam_system.dto.view;

import lombok.Data;
import lombok.EqualsAndHashCode;
import ru.tizer1908.vkr.eam_system.dto.SparePartDto;
import ru.tizer1908.vkr.eam_system.dto.shorts.DictionaryShortDto;

@Data
@EqualsAndHashCode(callSuper = true)
public class SparePartViewDto extends SparePartDto{
	private DictionaryShortDto category;
	private DictionaryShortDto unit;
}
