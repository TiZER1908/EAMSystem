package ru.tizer1908.vkr.eam_system.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;
import org.hibernate.annotations.UpdateTimestamp;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;
import ru.tizer1908.vkr.eam_system.model.enums.WorkOrderStatus;

@Entity
@Table(name = "work_orders")
@Data
@SQLDelete(sql = "UPDATE work_orders SET is_deleted = true, deleted_at = CURRENT_TIMESTAMP WHERE id = ?")
@SQLRestriction("is_deleted = false")
@EqualsAndHashCode(callSuper = true)
public class WorkOrder extends BaseEntity{
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "request_id")
	private Request request;
	
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "asset_id", nullable = false)
	private Asset asset;
	
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "master_id", nullable = false)
	private User master;
	
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "technician_id")
	private User technician;
	
	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 20)
	private WorkOrderStatus status;
	
	@Column(name = "planned_start_date")
	private LocalDate plannedStartDate;
	
	@Column(name = "planned_end_date")
	private LocalDate plannedEndDate;
	
	@Column(name = "actual_start_date")
	private LocalDateTime actualStartDate;
	
	@Column(name = "actual_end_date")
	private LocalDateTime actualEndDate;
	
	@Column(name = "cancel_reason", columnDefinition = "TEXT")
	private String cancelReason;
	
	@CreationTimestamp
	@Column(name = "created_at", nullable = false)
	private LocalDateTime createdAt;
	
	@UpdateTimestamp
	@Column(name = "updated_at", nullable = false)
	private LocalDateTime updatedAt;
}
