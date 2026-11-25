package ru.tizer1908.vkr.eam_system.service;

import ru.tizer1908.vkr.eam_system.model.User;

public interface UserService {
	User findByUsername(String username);
}
