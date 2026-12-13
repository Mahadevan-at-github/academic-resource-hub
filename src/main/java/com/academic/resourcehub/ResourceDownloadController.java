
package com.academic.resourcehub;

import com.academic.resourcehub.entity.Resource;
import com.academic.resourcehub.repository.ResourceRepository;
import com.academic.resourcehub.service.SupabaseStorageService;

import org.springframework.core.io.InputStreamResource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.security.access.prepost.PreAuthorize;

import software.amazon.awssdk.core.ResponseInputStream;
import software.amazon.awssdk.services.s3.model.GetObjectResponse;

@Controller
public class ResourceDownloadController {

    private final ResourceRepository resourceRepository;
    private final SupabaseStorageService storageService;

    public ResourceDownloadController(
            ResourceRepository resourceRepository,
            SupabaseStorageService storageService) {

        this.resourceRepository = resourceRepository;
        this.storageService = storageService;
    }

    // Download approved resources
    @GetMapping("/download/{id}")
    public ResponseEntity<org.springframework.core.io.Resource> downloadFile(
            @PathVariable Long id) {

        Resource resource = resourceRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Resource not found"));

        if (!"APPROVED".equals(resource.getStatus())) {
            return ResponseEntity.notFound().build();
        }

        return downloadFromCloud(resource);
    }

    // Admin download for rejected resources
    @GetMapping("/admin/download/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<org.springframework.core.io.Resource> downloadRejectedFile(
            @PathVariable Long id) {

        Resource resource = resourceRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Resource not found"));

        if (!"REJECTED".equals(resource.getStatus())) {
            return ResponseEntity.notFound().build();
        }

        return downloadFromCloud(resource);
    }

    // Retrieve the file from Supabase Storage
    private ResponseEntity<org.springframework.core.io.Resource> downloadFromCloud(
            Resource resource) {

        ResponseInputStream<GetObjectResponse> cloudFile =
                storageService.downloadFile(resource.getFilePath());

        Long fileSize = cloudFile.response().contentLength();

        InputStreamResource file =
                new InputStreamResource(cloudFile);

        ResponseEntity.BodyBuilder response = ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment()
                                .filename(resource.getFileName())
                                .build()
                                .toString()
                );

        if (fileSize != null) {
            response.contentLength(fileSize);
        }

        return response.body(file);
    }
}
