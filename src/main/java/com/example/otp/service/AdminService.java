package com.example.otp.service;

import com.example.otp.dto.UserDto;
import com.example.otp.repo.UserRepo;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AdminService {

    private final UserRepo userRepo;

    public AdminService(UserRepo userRepo) {
        this.userRepo = userRepo;
    }

    public List<UserDto> getAllNonAdmins() {
        return userRepo.findAllNonAdmins().stream()
                .map(u -> new UserDto(u.id(), u.login(), u.role()))
                .toList();
    }

    public void deleteUser(int id) {
        userRepo.deleteById(id);
    }
}
