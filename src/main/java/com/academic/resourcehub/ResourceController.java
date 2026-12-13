
package com.academic.resourcehub;

import com.academic.resourcehub.entity.Resource;
import com.academic.resourcehub.entity.User;
import com.academic.resourcehub.repository.UserRepository;
import com.academic.resourcehub.service.ResourceService;
import com.academic.resourcehub.service.SupabaseStorageService;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.util.UUID;

@Controller
public class ResourceController {

    private final ResourceService resourceService;
    private final UserRepository userRepository;
    private final SupabaseStorageService storageService;

    public ResourceController(
            ResourceService resourceService,
            UserRepository userRepository,
            SupabaseStorageService storageService) {

        this.resourceService = resourceService;
        this.userRepository = userRepository;
        this.storageService = storageService;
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

        String objectKey = null;

        try {
            if (file.isEmpty()) {
                redirectAttributes.addFlashAttribute(
                        "errorMessage", "Please select a file!");
                return "redirect:/upload";
            }

            if (file.getSize() > 20 * 1024 * 1024) {
                redirectAttributes.addFlashAttribute(
                        "errorMessage",
                        "File size must not exceed 20 MB!");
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

            // Create a unique cloud storage object key
            String safeFileName = originalFileName
                    .replace("\\", "/");

            safeFileName = safeFileName.substring(
                    safeFileName.lastIndexOf("/") + 1);

            objectKey = UUID.randomUUID() + "_" + safeFileName;

            // Upload file to Supabase cloud storage
            storageService.uploadFile(file, objectKey);

            // Save resource details in the database
            Resource resource = new Resource();

            resource.setTitle(title);
            resource.setDescription(description);
            resource.setSubject(subject);
            resource.setSemester(semester);
            resource.setDepartment(department);
            resource.setCategory(category);
            resource.setFileName(safeFileName);

            // Store the cloud object key instead of a local file path
            resource.setFilePath(objectKey);

            resource.setUploadedBy(user);
            resource.setStatus("PENDING");

            resourceService.saveResource(resource);

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Resource uploaded successfully! Awaiting admin approval.");

            return "redirect:/upload";

        } catch (IOException | RuntimeException e) {

            // Remove uploaded cloud file if database saving fails
            if (objectKey != null) {
                try {
                    storageService.deleteFile(objectKey);
                } catch (RuntimeException ignored) {
                    // Preserve the original upload error
                }
            }

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "File upload failed. Please try again.");

            return "redirect:/upload";
        }
    }
}
