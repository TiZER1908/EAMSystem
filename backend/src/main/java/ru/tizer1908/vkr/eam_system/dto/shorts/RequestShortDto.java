package ru.tizer1908.vkr.eam_system.dto.shorts;

import lombok.Data;
import ru.tizer1908.vkr.eam_system.model.enums.RequestStatus;

@Data
public class RequestShortDto {
	private Long id;
	private RequestStatus status;
}
