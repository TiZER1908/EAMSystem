package ru.tizer1908.vkr.eam_system.controller;

import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;
import ru.tizer1908.vkr.eam_system.dto.SparePartDto;
import ru.tizer1908.vkr.eam_system.dto.filter.SparePartFilterDto;
import ru.tizer1908.vkr.eam_system.dto.view.SparePartViewDto;
import ru.tizer1908.vkr.eam_system.service.SparePartService;

@RestController
@RequestMapping("/api/spare-parts")
@RequiredArgsConstructor 
public class SparePartController {
	
	private final SparePartService sparePartService; 
	
	@GetMapping
	public Page<SparePartViewDto> getSpareParts(@ModelAttribute SparePartFilterDto filter) {
	    return sparePartService.getAllSpareParts(filter);
	}
	
	@ResponseStatus(HttpStatus.CREATED)
    @PostMapping()
    public SparePartDto createSparePart(@RequestBody SparePartDto sparePartDto) {
    	return sparePartService.createSparePart(sparePartDto); 
    }
    
    @GetMapping("/{id}")
	public SparePartViewDto getSparePart(@PathVariable Long id) {
		return sparePartService.findById(id);
	}
    
    @PutMapping("/{id}")
    public SparePartDto updateSparePart(@PathVariable Long id, @RequestBody SparePartDto sparePartDto) {
    	System.out.println(sparePartDto.getStockQuantity());
        return sparePartService.updateSparePart(id, sparePartDto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT) 
    public void deleteSparePart(@PathVariable Long id) {
    	sparePartService.deleteSparePart(id);
    }
}
