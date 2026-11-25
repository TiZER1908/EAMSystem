package ru.tizer1908.vkr.eam_system.model;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonIgnore;

@Data
@MappedSuperclass
public class BaseEntity {
	
	@JsonIgnore
	@Column(name = "is_deleted", nullable = false)
	private Boolean isDeleted = false;
	
	@JsonIgnore
	@Column(name = "deleted_at")
	private LocalDateTime deletedAt;
	
	@JsonIgnore
	@Column (name = "deleted_by")
	private Long deletedBy;
	
}
