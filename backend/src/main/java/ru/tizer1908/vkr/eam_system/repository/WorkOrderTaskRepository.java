package ru.tizer1908.vkr.eam_system.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import ru.tizer1908.vkr.eam_system.model.WorkOrderTask;

@Repository
public interface WorkOrderTaskRepository extends JpaRepository<WorkOrderTask, Long>{
	List<WorkOrderTask> findAllByWorkOrderIdOrderBySortOrderAsc(Long workOrderId);
}
