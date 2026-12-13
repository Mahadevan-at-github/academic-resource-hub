
package com.academic.resourcehub.repository;

import com.academic.resourcehub.entity.Resource;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ResourceRepository extends JpaRepository<Resource, Long> {

    List<Resource> findByStatus(String status);

    List<Resource> findByCategoryAndStatus(String category, String status);

    List<Resource> findByTitleContainingIgnoreCaseAndStatus(
            String title, String status);

    List<Resource> findBySubjectContainingIgnoreCaseAndStatus(
            String subject, String status);

    // Filter resources by semester
    List<Resource> findBySemesterAndStatus(
            String semester, String status);

            // Find resources uploaded by a specific user
    List<Resource> findByUploadedByEmailOrderByUploadedAtDesc(
            String email);
}
