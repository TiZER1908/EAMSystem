package ru.tizer1908.vkr.monitoring_service.controller;

import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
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
import ru.tizer1908.vkr.monitoring_service.dto.PasswordDto;
import ru.tizer1908.vkr.monitoring_service.dto.UserDto;
import ru.tizer1908.vkr.monitoring_service.dto.filter.UserFilterDto;
import ru.tizer1908.vkr.monitoring_service.service.UserService;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor 
public class UserController {
	
	private final UserService userService;
	
	@GetMapping
	public Page<UserDto> getUsers(@ModelAttribute UserFilterDto filter) {
	    return userService.getUsers(filter);
	}
	
	@ResponseStatus(HttpStatus.CREATED)
    @PostMapping()
    public UserDto createUser(@RequestBody UserDto userDto) {
    	return userService.createUser(userDto); 
    }
    
    @GetMapping("/{id}")
	public UserDto getUser(@PathVariable Long id) {
		return userService.getUser(id);
	}
    
    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}")
    public UserDto updateUser(@PathVariable Long id, @RequestBody UserDto userDto) {
        return userService.updateUser(id, userDto);
    }
    
    @PutMapping("/{id}/profile")
    public UserDto updateProfile(@PathVariable Long id, @RequestBody UserDto userDto) {
        return userService.updateProfile(id, userDto);
    }
    
    @PostMapping("/{id}/change-password")
    public void changePassword(@PathVariable Long id, @RequestBody PasswordDto password) {
    	userService.changePassword(id, password);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT) 
    public void deleteUser(@PathVariable Long id) {
    	userService.deleteUser(id);
    }
}
