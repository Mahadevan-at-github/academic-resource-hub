
package com.academic.resourcehub;

import com.academic.resourcehub.entity.Resource;
import com.academic.resourcehub.repository.ResourceRepository;


import org.springframework.core.io.FileSystemResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.security.access.prepost.PreAuthorize;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.io.IOException;

@Controller
public class ResourceDownloadController {

    private final ResourceRepository resourceRepository;

    public ResourceDownloadController(
            ResourceRepository resourceRepository) {
        this.resourceRepository = resourceRepository;
    }

    @GetMapping("/download/{id}")
    public ResponseEntity<org.springframework.core.io.Resource> downloadFile(
            @PathVariable Long id) throws IOException {

        Resource resource = resourceRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Resource not found"));

        if (!"APPROVED".equals(resource.getStatus())) {
            return ResponseEntity.notFound().build();
        }

        Path filePath = Paths.get(resource.getFilePath())
                .toAbsolutePath()
                .normalize();

        Path uploadDirectory = Paths.get("uploads")
                .toAbsolutePath()
                .normalize();

        if (!filePath.startsWith(uploadDirectory)) {
            return ResponseEntity.notFound().build();
        }

        FileSystemResource file = new FileSystemResource(filePath);

        if (!file.exists() || !file.isReadable()) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" +
                                resource.getFileName() + "\""
                )
                .body(file);
    }

    @GetMapping("/admin/download/{id}")
@PreAuthorize("hasRole('ADMIN')")
public ResponseEntity<org.springframework.core.io.Resource> downloadRejectedFile(
        @PathVariable Long id) throws IOException {

    Resource resource = resourceRepository.findById(id)
            .orElseThrow(() ->
                    new IllegalArgumentException("Resource not found"));

    if (!"REJECTED".equals(resource.getStatus())) {
        return ResponseEntity.notFound().build();
    }

    Path filePath = Paths.get(resource.getFilePath())
            .toAbsolutePath()
            .normalize();

    Path uploadDirectory = Paths.get("uploads")
            .toAbsolutePath()
            .normalize();

    if (!filePath.startsWith(uploadDirectory)) {
        return ResponseEntity.notFound().build();
    }

    FileSystemResource file = new FileSystemResource(filePath);

    if (!file.exists() || !file.isReadable()) {
        return ResponseEntity.notFound().build();
    }

    return ResponseEntity.ok()
            .contentType(MediaType.APPLICATION_OCTET_STREAM)
            .header(
                    HttpHeaders.CONTENT_DISPOSITION,
                    "attachment; filename=\"" +
                            resource.getFileName() + "\""
            )
            .body(file);
}
}
