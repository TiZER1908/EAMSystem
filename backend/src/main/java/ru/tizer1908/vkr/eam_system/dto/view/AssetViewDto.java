package ru.tizer1908.vkr.eam_system.dto.view;

import lombok.Data;
import lombok.EqualsAndHashCode;
import ru.tizer1908.vkr.eam_system.dto.AssetDto;
import ru.tizer1908.vkr.eam_system.dto.shorts.DictionaryShortDto;
import ru.tizer1908.vkr.eam_system.dto.shorts.UserShortDto;

@Data
@EqualsAndHashCode(callSuper = true)
public class AssetViewDto extends AssetDto{
	private DictionaryShortDto assetType;
	private DictionaryShortDto location;
	private UserShortDto responsibleUser;
}

