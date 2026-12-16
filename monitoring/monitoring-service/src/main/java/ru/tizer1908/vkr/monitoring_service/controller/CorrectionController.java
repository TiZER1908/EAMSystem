package ru.tizer1908.vkr.monitoring_service.controller;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;
import ru.tizer1908.vkr.monitoring_service.service.CorrectionService;

@RestController
@RequestMapping("/api/correction")
@RequiredArgsConstructor 
public class CorrectionController {
	
	private final CorrectionService correctionService;
	
	@PreAuthorize("hasRole('ADMIN')")
	@PostMapping("/switchover")
	public void switchover(@RequestParam String targetNode) {
		correctionService.switchover(targetNode);
	}
	
	@PreAuthorize("hasRole('ADMIN')")
	@PostMapping("/restart/{targetNode}")
	public void restartNode(@PathVariable String targetNode) {
		correctionService.restartNode(targetNode);
	}
	
	@PreAuthorize("hasRole('ADMIN')")
	@PatchMapping("/pause")
	public void pauseNode(@RequestParam Boolean isPaused) {
		correctionService.pausePatroni(isPaused);
	}
	
	@PreAuthorize("hasRole('ADMIN')")
	@PostMapping("/failover")
	public void failover(@RequestParam String targetNode) {
		correctionService.failover(targetNode);
	}
}
