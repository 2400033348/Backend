package com.klu.controller;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.klu.entity.Project;
import com.klu.service.ProjectService;

@RestController
@RequestMapping("/api/projects")
@CrossOrigin(
    origins = {
        "http://localhost:5176",
        "http://localhost:5173",
        "http://localhost:3000",
        "https://fullstack-production-f52c.up.railway.app"
    },
    allowedHeaders = "*",
    methods = {RequestMethod.GET, RequestMethod.POST, RequestMethod.PUT, RequestMethod.DELETE, RequestMethod.OPTIONS}
)
public class ProjectController {

    @Autowired
    private ProjectService projectService;

    private final String uploadDir = System.getProperty("user.dir") + File.separator + "uploads";

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Project createProject(
            @RequestParam("title") String title,
            @RequestParam("description") String description,
            @RequestParam("studentName") String studentName,
            @RequestParam("studentEmail") String studentEmail,
            @RequestParam("assignedAdmin") String assignedAdmin,
            @RequestParam("file") MultipartFile file
    ) throws IOException {

        File dir = new File(uploadDir);
        if (!dir.exists()) {
            dir.mkdirs();
        }

        String savedFileName = UUID.randomUUID() + "_" + file.getOriginalFilename();
        File savedFile = new File(dir, savedFileName);
        file.transferTo(savedFile);

        Project project = new Project();
        project.setTitle(title);
        project.setDescription(description);
        project.setStudentName(studentName);
        project.setStudentEmail(studentEmail);
        project.setAssignedAdmin(assignedAdmin);
        project.setFileName(file.getOriginalFilename());
        project.setFileUrl("/uploads/" + savedFileName);
        project.setStatus("pending");
        project.setFeedback("");
        project.setMarks(null);

        return projectService.saveProject(project);
    }

    @GetMapping
    public List<Project> getAllProjects() {
        return projectService.getAllProjects();
    }

    @GetMapping("/student/{email}")
    public List<Project> getStudentProjects(@PathVariable String email) {
        return projectService.getProjectsByStudent(email);
    }

    @GetMapping("/admin/{email}")
    public List<Project> getAdminProjects(@PathVariable String email) {
        return projectService.getProjectsByAdmin(email);
    }

    @PutMapping("/{id}/review")
    public Project updateProjectReview(@PathVariable Long id, @RequestBody Project updatedProject) {
        Project existing = projectService.getProjectById(id);
        if (existing != null) {
            existing.setStatus(updatedProject.getStatus());
            existing.setFeedback(updatedProject.getFeedback());
            existing.setMarks(updatedProject.getMarks());
            return projectService.updateProject(existing);
        }
        return null;
    }

    @PutMapping(value = "/{id}/file", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Project updateProjectFile(@PathVariable Long id, @RequestParam("file") MultipartFile file)
            throws IOException {

        Project existing = projectService.getProjectById(id);
        if (existing == null) {
            return null;
        }

        File dir = new File(uploadDir);
        if (!dir.exists()) {
            dir.mkdirs();
        }

        String savedFileName = UUID.randomUUID() + "_" + file.getOriginalFilename();
        File savedFile = new File(dir, savedFileName);
        file.transferTo(savedFile);

        existing.setFileName(file.getOriginalFilename());
        existing.setFileUrl("/uploads/" + savedFileName);

        return projectService.updateProject(existing);
    }

    @DeleteMapping("/{id}")
    public String deleteProject(@PathVariable Long id) {
        projectService.deleteProject(id);
        return "Project deleted successfully";
    }
}
