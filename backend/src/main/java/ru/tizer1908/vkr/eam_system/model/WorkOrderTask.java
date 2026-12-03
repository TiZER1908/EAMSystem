package ru.tizer1908.vkr.eam_system.model;

import java.time.LocalDateTime;

import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Entity
@Table(name = "work_order_tasks")
@Data
@SQLDelete(sql = "UPDATE work_order_tasks SET is_deleted = true, deleted_at = CURRENT_TIMESTAMP WHERE id = ?")
@SQLRestriction("is_deleted = false")
@EqualsAndHashCode(callSuper = true)
public class WorkOrderTask extends BaseEntity {
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "work_order_id", nullable = false)
	private WorkOrder workOrder;
	
	@Column(nullable = false, length = 255)
	private String name;
	
	@Column(length = 100)
	private String volume;
	
	@Column(name = "is_completed", nullable = false)
	private Boolean isCompleted = false;
	
	@Column(name = "completed_at")
	private LocalDateTime completedAt;
	
	@Column(name = "sort_order", nullable = false)
	private Integer sortOrder;
}
