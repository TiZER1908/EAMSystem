package ru.tizer1908.vkr.eam_system.dto.view;

import lombok.Data;
import lombok.EqualsAndHashCode;
import ru.tizer1908.vkr.eam_system.dto.RequestDto;
import ru.tizer1908.vkr.eam_system.dto.shorts.AssetShortDto;
import ru.tizer1908.vkr.eam_system.dto.shorts.UserShortDto;

@Data
@EqualsAndHashCode(callSuper = true)
public class RequestViewDto extends RequestDto{
	private AssetShortDto asset;
	private UserShortDto author;
}
