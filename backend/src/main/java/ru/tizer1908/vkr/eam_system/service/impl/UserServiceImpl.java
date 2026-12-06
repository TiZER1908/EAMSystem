package ru.tizer1908.vkr.eam_system.service.impl;

import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import ru.tizer1908.vkr.eam_system.dto.UserDto;
import ru.tizer1908.vkr.eam_system.exception.ValidationException;
import ru.tizer1908.vkr.eam_system.model.User;
import ru.tizer1908.vkr.eam_system.model.enums.UserRole;
import ru.tizer1908.vkr.eam_system.model.enums.UserStatus;
import ru.tizer1908.vkr.eam_system.repository.UserRepository;
import ru.tizer1908.vkr.eam_system.service.UserService;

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
	    admin.setEmail(dto.getEmail());
	    admin.setLastName(dto.getLastName());
	    admin.setFirstName(dto.getFirstName());
	    admin.setRole(UserRole.ADMIN);
	    admin.setStatus(UserStatus.ACTIVE);
	    userRepository.save(admin);
	}

}
