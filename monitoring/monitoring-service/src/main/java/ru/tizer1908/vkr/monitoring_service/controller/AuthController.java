package ru.tizer1908.vkr.monitoring_service.controller;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import lombok.RequiredArgsConstructor;
import ru.tizer1908.vkr.monitoring_service.dto.LoginRequest;
import ru.tizer1908.vkr.monitoring_service.dto.LoginResponse;
import ru.tizer1908.vkr.monitoring_service.dto.UserDto;
import ru.tizer1908.vkr.monitoring_service.model.User;
import ru.tizer1908.vkr.monitoring_service.model.enums.UserRole;
import ru.tizer1908.vkr.monitoring_service.security.JwtService;
import ru.tizer1908.vkr.monitoring_service.service.UserService;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor 
public class AuthController {
	
	private final AuthenticationManager authenticationManager;
	private final JwtService jwtService;
	private final UserService userService;
	
	@PostMapping("/login")
	public LoginResponse login(@RequestBody LoginRequest request) {
		try {
		Authentication authentication = authenticationManager.authenticate(
			new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword()));
		UserDetails userDetails = (UserDetails) authentication.getPrincipal();
		UserDto user = userService.findByUsername(userDetails.getUsername());      
		String token = jwtService.generateToken(userDetails, user);
		return new LoginResponse(token);
		} catch (AuthenticationException e) {
	        throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Неверный логин или пароль");
	    }
	}
	
	@GetMapping("/setup-status")
	public Map<String, Boolean> getSetupStatus() {
	    boolean isEmpty = !userService.haveRole(UserRole.ADMIN);
	    return Map.of("needsSetup", isEmpty);
	}
	
	@PostMapping("/setup")
	public ResponseEntity<?> setupAdmin(@RequestBody UserDto dto) {
		userService.setupAdmin(dto);
	    return ResponseEntity.ok(Map.of("message", "Администратор успешно создан"));
	}
}
