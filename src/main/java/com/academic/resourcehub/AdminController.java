
package com.academic.resourcehub;

import com.academic.resourcehub.entity.Resource;
import com.academic.resourcehub.entity.User;
import com.academic.resourcehub.repository.ResourceRepository;
import com.academic.resourcehub.repository.UserRepository;
import com.academic.resourcehub.service.SupabaseStorageService;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.nio.file.Paths;

@Controller
@RequestMapping("/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final ResourceRepository resourceRepository;
    private final UserRepository userRepository;
    private final SupabaseStorageService storageService;

    public AdminController(
            ResourceRepository resourceRepository,
            UserRepository userRepository,
            SupabaseStorageService storageService) {

        this.resourceRepository = resourceRepository;
        this.userRepository = userRepository;
        this.storageService = storageService;
    }

    @GetMapping
    public String showDashboard(Model model) {

        model.addAttribute("pendingResources",
                resourceRepository.findByStatus("PENDING"));

        model.addAttribute("approvedResources",
                resourceRepository.findByStatus("APPROVED"));

        model.addAttribute("rejectedResources",
                resourceRepository.findByStatus("REJECTED"));

        model.addAttribute("rejectedCount",
                resourceRepository.findByStatus("REJECTED").size());

        model.addAttribute("users",
                userRepository.findAll().stream()
                        .filter(user -> user.getRole() != User.Role.ADMIN)
                        .toList());

        model.addAttribute("totalUsers",
                userRepository.count() - userRepository.findAll().stream()
                        .filter(user -> user.getRole() == User.Role.ADMIN)
                        .count());

        model.addAttribute("totalResources",
                resourceRepository.count());

        model.addAttribute("pendingCount",
                resourceRepository.findByStatus("PENDING").size());

        model.addAttribute("approvedCount",
                resourceRepository.findByStatus("APPROVED").size());

        return "admin";
    }

    @PostMapping("/approve/{id}")
    public String approveResource(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes) {

        Resource resource = resourceRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Resource not found"));

        resource.setStatus("APPROVED");
        resourceRepository.save(resource);

        redirectAttributes.addFlashAttribute(
                "successMessage", "Resource approved successfully!");

        return "redirect:/admin";
    }

    @PostMapping("/reject/{id}")
    public String rejectResource(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes) {

        Resource resource = resourceRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Resource not found"));

        resource.setStatus("REJECTED");
        resourceRepository.save(resource);

        redirectAttributes.addFlashAttribute(
                "successMessage", "Resource rejected successfully!");

        return "redirect:/admin";
    }

    // Delete a resource and its cloud file
    @PostMapping("/delete/{id}")
    public String deleteResource(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes) {

        Resource resource = resourceRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Resource not found"));

        try {
            String objectKey = resource.getFilePath();

            // Older resources may still have local file paths.
            // New cloud uploads use relative object keys.
            boolean isCloudObjectKey = objectKey != null
                    && !Paths.get(objectKey).isAbsolute()
                    && !objectKey.startsWith("uploads/")
                    && !objectKey.startsWith("uploads\\");

            if (isCloudObjectKey) {
                storageService.deleteFile(objectKey);
            }

            resourceRepository.delete(resource);

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Resource deleted successfully!");

        } catch (Exception e) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Unable to delete resource. Please try again.");
        }

        return "redirect:/admin";
    }
}
