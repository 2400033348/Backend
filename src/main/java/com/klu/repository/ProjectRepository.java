package com.klu.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import com.klu.entity.Project;

public interface ProjectRepository extends JpaRepository<Project, Long> {
    List<Project> findByStudentEmail(String studentEmail);
    List<Project> findByAssignedAdmin(String assignedAdmin);
}
