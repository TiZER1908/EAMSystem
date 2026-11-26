package ru.tizer1908.vkr.eam_system.dto;

import lombok.Data;
import ru.tizer1908.vkr.eam_system.model.AssetStatus;

@Data
public class AssetFilterDto {
	private String search;
	private String status;
	private int page = 1;
	private int size = 20;
}

/*export interface AssetFilter {
  search: string
  status: AssetStatus | 'ALL'
  page: number
  size: number
}*/