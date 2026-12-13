
package com.academic.resourcehub.service;

import com.academic.resourcehub.entity.Resource;
import com.academic.resourcehub.repository.ResourceRepository;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ResourceService {

    private final ResourceRepository resourceRepository;

    public ResourceService(ResourceRepository resourceRepository) {
        this.resourceRepository = resourceRepository;
    }

    // Save a new resource
    public Resource saveResource(Resource resource) {
        return resourceRepository.save(resource);
    }

    // Get all approved resources
    public List<Resource> getApprovedResources() {
        return resourceRepository.findByStatus("APPROVED");
    }

    // Get resources awaiting approval
    public List<Resource> getPendingResources() {
        return resourceRepository.findByStatus("PENDING");
    }

    // Search resources by title
    public List<Resource> searchByTitle(String title) {
        return resourceRepository
                .findByTitleContainingIgnoreCaseAndStatus(
                        title, "APPROVED");
    }

    // Search resources by subject
    public List<Resource> searchBySubject(String subject) {
        return resourceRepository
                .findBySubjectContainingIgnoreCaseAndStatus(
                        subject, "APPROVED");
    }

    // Filter resources by category
    public List<Resource> getResourcesByCategory(String category) {
        return resourceRepository
                .findByCategoryAndStatus(category, "APPROVED");
    }
    //This method retrieves only approved resources from the selected semester.
    public List<Resource> getResourcesBySemester(String semester) {
    return resourceRepository.findBySemesterAndStatus(
            semester, "APPROVED");
}

public List<Resource> getMyUploads(String email) {
    return resourceRepository
            .findByUploadedByEmailOrderByUploadedAtDesc(email);
}

}
