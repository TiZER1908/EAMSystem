package ru.tizer1908.vkr.monitoring_service.service.impl;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import ru.tizer1908.vkr.monitoring_service.exception.ResourceNotFoundException;
import ru.tizer1908.vkr.monitoring_service.dto.MonitoringEventDto;
import ru.tizer1908.vkr.monitoring_service.dto.filter.EventFilterDto;
import ru.tizer1908.vkr.monitoring_service.exception.ValidationException;
import ru.tizer1908.vkr.monitoring_service.mapper.EventMapper;
import ru.tizer1908.vkr.monitoring_service.model.Event;
import ru.tizer1908.vkr.monitoring_service.model.enums.EventType;
import ru.tizer1908.vkr.monitoring_service.repository.EventRepository;
import ru.tizer1908.vkr.monitoring_service.service.EventService;

@Service
@RequiredArgsConstructor
public class EventServiceImpl implements EventService{
	
	private final EventRepository eventRepository;

	@Override
	public Page<MonitoringEventDto> getAllEvents(EventFilterDto filter) {
		int pageNumber = (filter.getPage() > 0)	? filter.getPage() - 1 : 0;
	    int pageSize = (filter.getSize() > 0) ? filter.getSize() : 20;
	    Pageable pageable = PageRequest.of(pageNumber, pageSize, Sort.by("timestamp").ascending());
	    EventType type = null;
	    if (filter.getType() != null && !"ALL".equalsIgnoreCase(filter.getType())) {
	        try {
	            type = EventType.valueOf(filter.getType());
	        } catch (IllegalArgumentException e) {
	            throw new ValidationException("Недопустимый тип: " + filter.getType());
	        }
	    }
	    String search = (filter.getSearch() != null && !filter.getSearch().isBlank())
	            ? filter.getSearch().trim()	: "";
	    
	    Page<Event> eventsPage = eventRepository.findAllWithFilters(search, type, pageable);
		return eventsPage.map(EventMapper::toDto);
	}

	@Override
	public MonitoringEventDto log(EventType type, String text) {
		Event event = new Event();
		event.setType(type);
		event.setMessage(text);
		return EventMapper.toDto(eventRepository.save(event));
	}

	@Override
	public MonitoringEventDto findFirstByMessage(String text) {
		Event event = eventRepository.findFirstByMessageOrderByTimestampDesc(text)
				.orElseThrow(() -> new ResourceNotFoundException("Событие не найдено"));
		return EventMapper.toDto(event);
	}

}
