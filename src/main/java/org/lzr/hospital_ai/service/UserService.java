package org.lzr.hospital_ai.service;
import org.lzr.hospital_ai.entity.User;

import java.util.List;

public interface UserService {
    User login(String username, String password);
    int register(User user);
    List<User> findAll();
    User findById(Long id);
    int updateUserInfo(User user);
    int deleteById(Long id);
}