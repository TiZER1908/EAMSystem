package ru.tizer1908.vkr.eam_system.service.impl;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import ru.tizer1908.vkr.eam_system.dto.PasswordDto;
import ru.tizer1908.vkr.eam_system.dto.UserDto;
import ru.tizer1908.vkr.eam_system.dto.filter.UserFilterDto;
import ru.tizer1908.vkr.eam_system.exception.ValidationException;
import ru.tizer1908.vkr.eam_system.mapper.UserMapper;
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
	    admin.setEmail(dto.getEmail());
	    admin.setLastName(dto.getLastName());
	    admin.setFirstName(dto.getFirstName());
	    admin.setRole(UserRole.ADMIN);
	    admin.setStatus(UserStatus.ACTIVE);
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
	    UserStatus status = null;
	    if (filter.getStatus() != null && !"ALL".equalsIgnoreCase(filter.getStatus())) {
	        status = UserStatus.valueOf(filter.getStatus());
	    }
	    Page<User> users = userRepository.findAllWithFilters(search, role, status, pageable);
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
	    user.setEmail(dto.getEmail());
	    user.setLastName(dto.getLastName());
	    user.setFirstName(dto.getFirstName());
	    user.setMiddleName(dto.getMiddleName());
	    user.setPhone(dto.getPhone());
	    user.setRole(dto.getRole());
	    user.setStatus(UserStatus.ACTIVE);
		return UserMapper.toDto(userRepository.save(user));
	}

	@Override
	public UserDto updateUser(Long Id, UserDto dto) {
		User user = userRepository.findById(Id)
				.orElseThrow(() -> new UsernameNotFoundException("Пользователь не найден"));
		user.setUsername(dto.getUsername());
	    user.setPasswordHash(passwordEncoder.encode(dto.getPassword()));
	    user.setEmail(dto.getEmail());
	    user.setLastName(dto.getLastName());
	    user.setFirstName(dto.getFirstName());
	    user.setMiddleName(dto.getMiddleName());
	    user.setPhone(dto.getPhone());
	    user.setRole(dto.getRole());
	    user.setStatus(dto.getStatus());
		return UserMapper.toDto(userRepository.save(user));
	}

	@Override
	public UserDto updateProfile(Long Id, UserDto dto) {
		User user = userRepository.findById(Id)
				.orElseThrow(() -> new UsernameNotFoundException("Пользователь не найден"));
	    user.setEmail(dto.getEmail());
	    user.setLastName(dto.getLastName());
	    user.setFirstName(dto.getFirstName());
	    user.setMiddleName(dto.getMiddleName());
	    user.setPhone(dto.getPhone());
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
	public void setStatus(Long Id, UserStatus status) {
		User user = userRepository.findById(Id)
				.orElseThrow(() -> new UsernameNotFoundException("Пользователь не найден"));
		user.setStatus(status);
		userRepository.save(user);
	}
	
	@Override
	public void deleteUser(Long Id) {
		User user = userRepository.findById(Id)
				.orElseThrow(() -> new UsernameNotFoundException("Пользователь не найден"));
		userRepository.delete(user);
	}

}
