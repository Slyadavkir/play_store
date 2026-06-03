package com.playstore.user.service;

import com.playstore.user.dto.UserDto;
import java.util.Map;

public interface UserService {
    UserDto registerUser(UserDto userDto);
    String loginUser(String username, String password);
    UserDto getUserById(Long userId);
}
