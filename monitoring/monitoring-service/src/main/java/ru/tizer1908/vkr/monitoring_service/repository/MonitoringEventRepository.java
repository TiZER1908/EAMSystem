package ru.tizer1908.vkr.monitoring_service.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import ru.tizer1908.vkr.monitoring_service.model.MonitoringEvent;

public interface MonitoringEventRepository extends JpaRepository<MonitoringEvent, Long>{

}
