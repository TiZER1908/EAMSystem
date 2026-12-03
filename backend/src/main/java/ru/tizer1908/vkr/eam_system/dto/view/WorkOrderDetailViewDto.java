package ru.tizer1908.vkr.eam_system.dto.view;

import java.util.List;

import lombok.Data;
import lombok.EqualsAndHashCode;
import ru.tizer1908.vkr.eam_system.dto.WorkOrderTaskDto;

@Data
@EqualsAndHashCode(callSuper = true)
public class WorkOrderDetailViewDto extends WorkOrderViewDto{
	private List<WorkOrderTaskDto> tasks;
	private List<WorkOrderSparePartViewDto> spareParts;
}
