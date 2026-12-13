package ru.tizer1908.vkr.eam_system.controller;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;
import ru.tizer1908.vkr.eam_system.dto.PasswordDto;
import ru.tizer1908.vkr.eam_system.model.enums.UserStatus;
import ru.tizer1908.vkr.eam_system.service.UserService;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor 
public class AdminController {
	
	private final UserService userService;
	
	@PatchMapping("/users/{id}/block")
    public void blockUser(@PathVariable Long id) {
    	userService.setStatus(id, UserStatus.BLOCKED);
    }
    
    @PatchMapping("/users/{id}/unblock")
    public void unblockUser(@PathVariable Long id) {
    	userService.setStatus(id, UserStatus.ACTIVE);
    }
	
	@PostMapping("/users/{id}/change-password")
    public void changePassword(@PathVariable Long id, @RequestBody PasswordDto password) {
    	userService.changePassword(id, password.getNewPassword());
    }
}
