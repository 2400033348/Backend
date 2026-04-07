package com.klu.service;

import com.klu.entity.User;
import com.klu.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List; // ✅ added

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    // ✅ REGISTER
    public User registerUser(User user) {
        return userRepository.save(user);
    }

    // ✅ LOGIN
    public User login(String email, String password) {
        User user = userRepository.findByEmail(email);

        if (user != null && user.getPassword().equals(password)) {
            return user;
        }

        return null;
    }

    // ✅ NEW METHOD (GET ALL ADMINS)
    public List<User> getAdmins() {
        return userRepository.findByRole("ADMIN");
    }
}