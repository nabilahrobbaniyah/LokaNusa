package com.lokanusa.backend.user;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    public long countUsers() {
        return userRepository.count();
    }

    public List<User> findAllUsers() {
        return userRepository.findAll();
    }

    public User findById(Integer id) {
        return userRepository.findById(id).orElse(null);
    }

    public boolean blockUser(Integer userId) {
        return userRepository.findById(userId)
                .map(user -> {
                    user.setIsBlocked(true);
                    userRepository.save(user);
                    return true;
                })
                .orElse(false);
    }

    public boolean unblockUser(Integer userId) {
        return userRepository.findById(userId)
                .map(user -> {
                    user.setIsBlocked(false);
                    userRepository.save(user);
                    return true;
                })
                .orElse(false);
    }
}
