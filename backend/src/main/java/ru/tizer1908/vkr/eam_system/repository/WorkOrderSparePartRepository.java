package ru.tizer1908.vkr.eam_system.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import ru.tizer1908.vkr.eam_system.model.WorkOrderSparePart;

@Repository
public interface WorkOrderSparePartRepository extends JpaRepository<WorkOrderSparePart, Long>{
	List<WorkOrderSparePart> findAllByWorkOrderId(Long workOrderId);
}
