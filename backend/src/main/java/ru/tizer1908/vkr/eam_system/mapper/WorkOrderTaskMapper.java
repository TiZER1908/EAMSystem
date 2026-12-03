package ru.tizer1908.vkr.eam_system.mapper;

import ru.tizer1908.vkr.eam_system.dto.WorkOrderTaskDto;
import ru.tizer1908.vkr.eam_system.model.WorkOrderTask;

public class WorkOrderTaskMapper {
	 public static WorkOrderTaskDto toDto(WorkOrderTask wot) {
		 WorkOrderTaskDto dto = new WorkOrderTaskDto();
		 dto.setId(wot.getId());
		 dto.setName(wot.getName());
		 dto.setVolume(wot.getVolume());
		 dto.setIsCompleted(wot.getIsCompleted());
		 dto.setCompletedAt(dto.getCompletedAt());
		 dto.setSortOrder(wot.getSortOrder());
		 return dto;
	 }
}
