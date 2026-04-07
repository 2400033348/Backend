package com.klu.repository;

import com.klu.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List; // ✅ correct place

public interface UserRepository extends JpaRepository<User, Long> {

    User findByEmail(String email);

    List<User> findByRole(String role);
}