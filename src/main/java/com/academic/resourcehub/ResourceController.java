
package com.academic.resourcehub;

import com.academic.resourcehub.entity.Resource;
import com.academic.resourcehub.entity.User;
import com.academic.resourcehub.repository.UserRepository;
import com.academic.resourcehub.service.ResourceService;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;

import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

@Controller
public class ResourceController {

    private final ResourceService resourceService;
    private final UserRepository userRepository;

    private final Path uploadDirectory =
            Paths.get("uploads").toAbsolutePath().normalize();

    public ResourceController(ResourceService resourceService,
                              UserRepository userRepository) {
        this.resourceService = resourceService;
        this.userRepository = userRepository;
    }

    // Display upload page
    @GetMapping("/upload")
    public String showUploadPage() {
        return "upload";
    }

    // Process uploaded resource
    @PostMapping("/upload")
    public String uploadResource(
            @RequestParam("title") String title,
            @RequestParam("description") String description,
            @RequestParam("subject") String subject,
            @RequestParam("semester") String semester,
            @RequestParam("department") String department,
            @RequestParam("category") String category,
            @RequestParam("file") MultipartFile file,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        try {
            if (file.isEmpty()) {
                redirectAttributes.addFlashAttribute(
                        "errorMessage", "Please select a file!");
                return "redirect:/upload";
            }

            if (file.getSize() > 20 * 1024 * 1024) {
                redirectAttributes.addFlashAttribute(
                        "errorMessage", "File size must not exceed 20 MB!");
                return "redirect:/upload";
            }

            String originalFileName = file.getOriginalFilename();

            if (originalFileName == null ||
                    !originalFileName.matches(
                            "(?i).+\\.(pdf|doc|docx|ppt|pptx)$")) {
                redirectAttributes.addFlashAttribute(
                        "errorMessage",
                        "Only PDF, DOC, DOCX, PPT and PPTX files are allowed!");
                return "redirect:/upload";
            }

            User user = userRepository.findByEmail(authentication.getName())
                    .orElseThrow(() ->
                            new IllegalStateException("User not found"));

            Files.createDirectories(uploadDirectory);

            String storedFileName = UUID.randomUUID() + "_" +
                    Paths.get(originalFileName).getFileName();

            Path destination = uploadDirectory.resolve(storedFileName)
                    .normalize();

            if (!destination.startsWith(uploadDirectory)) {
                throw new IOException("Invalid file path");
            }

            Files.copy(file.getInputStream(), destination,
                    StandardCopyOption.REPLACE_EXISTING);

            Resource resource = new Resource();
            resource.setTitle(title);
            resource.setDescription(description);
            resource.setSubject(subject);
            resource.setSemester(semester);
            resource.setDepartment(department);
            resource.setCategory(category);
            resource.setFileName(originalFileName);
            resource.setFilePath(destination.toString());
            resource.setUploadedBy(user);
            resource.setStatus("PENDING");

            resourceService.saveResource(resource);

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Resource uploaded successfully! Awaiting admin approval.");

            return "redirect:/upload";

        } catch (IOException e) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage", "File upload failed. Please try again.");
            return "redirect:/upload";
        }
    }
}
