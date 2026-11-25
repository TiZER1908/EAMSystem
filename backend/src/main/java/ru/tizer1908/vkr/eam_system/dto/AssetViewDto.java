package ru.tizer1908.vkr.eam_system.dto;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class AssetViewDto extends AssetDto{
	private DictionaryShortDto assetType;
	private DictionaryShortDto location;
	private UserShortDto responsibleUser;
}

