package ru.tizer1908.vkr.eam_system.model;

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
@Table(name = "work_order_spare_parts")
@Data
@SQLDelete(sql = "UPDATE work_order_spare_parts SET is_deleted = true, deleted_at = CURRENT_TIMESTAMP WHERE id = ?")
@SQLRestriction("is_deleted = false")
@EqualsAndHashCode(callSuper = true)
public class WorkOrderSparePart extends BaseEntity {
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "work_order_id", nullable = false)
	private WorkOrder workOrder;
	
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "spare_part_id", nullable = false)
	private SparePart sparePart;
	
	@Column(name = "planned_quantity")
	private Integer plannedQuantity;
	
	@Column(name = "actual_quantity")
	private Integer actualQuantity;
	
	@Column(name = "is_planned", nullable = false)
	private Boolean isPlanned = true;
}
