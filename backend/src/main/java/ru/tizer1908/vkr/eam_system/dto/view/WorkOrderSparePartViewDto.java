package ru.tizer1908.vkr.eam_system.dto.view;

import lombok.Data;
import lombok.EqualsAndHashCode;
import ru.tizer1908.vkr.eam_system.dto.WorkOrderSparePartDto;

@Data
@EqualsAndHashCode(callSuper = true)
public class WorkOrderSparePartViewDto extends WorkOrderSparePartDto {
	private String sparePartName;
}
