package ru.tizer1908.vkr.eam_system.dto.view;

import lombok.Data;
import lombok.EqualsAndHashCode;
import ru.tizer1908.vkr.eam_system.dto.WorkOrderDto;
import ru.tizer1908.vkr.eam_system.dto.shorts.AssetShortDto;
import ru.tizer1908.vkr.eam_system.dto.shorts.RequestShortDto;
import ru.tizer1908.vkr.eam_system.dto.shorts.UserShortDto;

@Data
@EqualsAndHashCode(callSuper = true)
public class WorkOrderViewDto extends WorkOrderDto{
	private RequestShortDto request;
	private AssetShortDto asset;
	private UserShortDto master;
	private UserShortDto technician;
}
