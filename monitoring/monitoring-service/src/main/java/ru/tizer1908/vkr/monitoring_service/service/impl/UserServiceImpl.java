package ru.tizer1908.vkr.monitoring_service.service.impl;

import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import ru.tizer1908.vkr.monitoring_service.dto.UserDto;
import ru.tizer1908.vkr.monitoring_service.exception.ValidationException;
import ru.tizer1908.vkr.monitoring_service.model.User;
import ru.tizer1908.vkr.monitoring_service.model.enums.UserRole;
import ru.tizer1908.vkr.monitoring_service.repository.UserRepository;
import ru.tizer1908.vkr.monitoring_service.service.UserService;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

	private final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder;
	
	@Override
	public User findByUsername(String username) {
		 return userRepository.findByUsername(username)
				 .orElseThrow(() -> new UsernameNotFoundException("Пользователь с логином " + username + " не найден"));
	}

	@Override
	public boolean haveRole(UserRole role) {
		return userRepository.existsByRole(role);
	}

	@Override
	public void setupAdmin(UserDto dto) {
		if (haveRole(UserRole.ADMIN)) {
			throw new ValidationException("Система уже инициализирована");
		}
		User admin = new User();
	    admin.setUsername(dto.getUsername());
	    admin.setPasswordHash(passwordEncoder.encode(dto.getPassword()));
	    admin.setLastName(dto.getLastName());
	    admin.setFirstName(dto.getFirstName());
	    admin.setRole(UserRole.ADMIN);
	    userRepository.save(admin);
	}

}
