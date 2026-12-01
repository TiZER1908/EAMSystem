package ru.tizer1908.vkr.eam_system.dto.view;

import java.util.List;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class WorkOrderDetailViewDto extends WorkOrderViewDto{
	private List<WorkOrderSparePartViewDto> spareParts;
}
