package ru.tizer1908.vkr.eam_system.controller;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.CrossOrigin;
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
import ru.tizer1908.vkr.eam_system.dto.AssetDto;
import ru.tizer1908.vkr.eam_system.dto.AssetFilterDto;
import ru.tizer1908.vkr.eam_system.dto.AssetViewDto;
import ru.tizer1908.vkr.eam_system.service.AssetService;

@RestController
@RequestMapping("/api/assets")
@RequiredArgsConstructor 
public class AssetController {
	
	private final AssetService assetService;
	
	@GetMapping
	public Page<AssetViewDto> getAssets(@ModelAttribute AssetFilterDto filter) {
	    return assetService.getAssets(filter);
	}
	
	@ResponseStatus(HttpStatus.CREATED)
    @PostMapping()
    public AssetDto createAsset(@RequestBody AssetDto assetDto) {
    	return assetService.createAsset(assetDto); 
    }
    
    @GetMapping("/{id}")
	public AssetViewDto getAsset(@PathVariable Long id) {
		return assetService.findById(id);
	}
    
    @PutMapping("/{id}")
    public AssetDto updateAsset(@PathVariable Long id, @RequestBody AssetDto assetDto) {
        return assetService.updateAsset(id, assetDto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT) 
    public void deleteAsset(@PathVariable Long id) {
    	assetService.deleteAsset(id);
    }
}
