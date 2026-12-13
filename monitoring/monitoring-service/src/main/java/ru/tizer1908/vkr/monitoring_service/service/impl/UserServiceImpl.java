package ru.tizer1908.vkr.monitoring_service.service.impl;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import ru.tizer1908.vkr.monitoring_service.dto.PasswordDto;
import ru.tizer1908.vkr.monitoring_service.dto.UserDto;
import ru.tizer1908.vkr.monitoring_service.dto.filter.UserFilterDto;
import ru.tizer1908.vkr.monitoring_service.exception.ValidationException;
import ru.tizer1908.vkr.monitoring_service.mapper.UserMapper;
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
	public UserDto findByUsername(String username) {
		 return UserMapper.toDto(userRepository.findByUsername(username)
				 .orElseThrow(() -> new UsernameNotFoundException("Пользователь с логином " + username + " не найден")));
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

	@Override
	public Page<UserDto> getUsers(UserFilterDto filter) {
		int pageNumber = (filter.getPage() > 0) ? filter.getPage() - 1 : 0;
	    Pageable pageable = PageRequest.of(pageNumber, filter.getSize(), Sort.by("lastName").ascending());
	    String search = (filter.getSearch() != null && !filter.getSearch().isBlank())
	            ? filter.getSearch().trim() : "";
	    UserRole role = null;
	    if (filter.getRole() != null && !"ALL".equalsIgnoreCase(filter.getRole())) {
	        role = UserRole.valueOf(filter.getRole());
	    }
	    Page<User> users = userRepository.findAllWithFilters(search, role, pageable);
	    return users.map(UserMapper::toDto); 
	}
	
	@Override
	public UserDto getUser(Long Id) {
		return UserMapper.toDto(userRepository.findById(Id)
				.orElseThrow(() -> new UsernameNotFoundException("Пользователь не найден")));
	}

	@Override
	public UserDto createUser(UserDto dto) {
		User user = new User();
	    user.setUsername(dto.getUsername());
	    user.setPasswordHash(passwordEncoder.encode(dto.getPassword()));
	    user.setLastName(dto.getLastName());
	    user.setFirstName(dto.getFirstName());
	    user.setMiddleName(dto.getMiddleName());
	    user.setRole(dto.getRole());
		return UserMapper.toDto(userRepository.save(user));
	}

	@Override
	public UserDto updateUser(Long Id, UserDto dto) {
		User user = userRepository.findById(Id)
				.orElseThrow(() -> new UsernameNotFoundException("Пользователь не найден"));
		user.setUsername(dto.getUsername());
	    user.setPasswordHash(passwordEncoder.encode(dto.getPassword()));
	    user.setLastName(dto.getLastName());
	    user.setFirstName(dto.getFirstName());
	    user.setMiddleName(dto.getMiddleName());
	    user.setRole(dto.getRole());
		return UserMapper.toDto(userRepository.save(user));
	}

	@Override
	public UserDto updateProfile(Long Id, UserDto dto) {
		User user = userRepository.findById(Id)
				.orElseThrow(() -> new UsernameNotFoundException("Пользователь не найден"));
	    user.setLastName(dto.getLastName());
	    user.setFirstName(dto.getFirstName());
	    user.setMiddleName(dto.getMiddleName());
		return UserMapper.toDto(userRepository.save(user));
	}
	
	@Override
	public void changePassword(Long Id, String password) {
		User user = userRepository.findById(Id)
				.orElseThrow(() -> new UsernameNotFoundException("Пользователь не найден"));
		user.setPasswordHash(passwordEncoder.encode(password));
		userRepository.save(user);
	}
	
	@Override
	public void changePassword(Long Id, PasswordDto password) {
		User user = userRepository.findById(Id)
				.orElseThrow(() -> new UsernameNotFoundException("Пользователь не найден"));
        if (!passwordEncoder.matches(password.getCurrentPassword(), user.getPasswordHash())) {
            throw new ValidationException("Текущий пароль введен неверно");
        }

        if (passwordEncoder.matches(password.getNewPassword(), user.getPasswordHash())) {
            throw new ValidationException("Новый пароль должен отличаться от текущего");
        }
		user.setPasswordHash(passwordEncoder.encode(password.getNewPassword()));
		userRepository.save(user);
	}
	
	@Override
	public void deleteUser(Long Id) {
		User user = userRepository.findById(Id)
				.orElseThrow(() -> new UsernameNotFoundException("Пользователь не найден"));
		userRepository.delete(user);
	}

}
