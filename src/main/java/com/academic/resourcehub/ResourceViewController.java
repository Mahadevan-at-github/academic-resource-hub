
package com.academic.resourcehub;

import com.academic.resourcehub.service.ResourceService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class ResourceViewController {

    private final ResourceService resourceService;

    public ResourceViewController(ResourceService resourceService) {
        this.resourceService = resourceService;
    }

    // Display all approved resources
    @GetMapping("/resources")
    public String showResources(Model model) {

        model.addAttribute(
                "resources",
                resourceService.getApprovedResources()
        );

        return "resources";
    }

    // Search resources by title
    @GetMapping("/search")
    public String searchResources(
            @RequestParam("keyword") String keyword,
            Model model) {

        model.addAttribute(
                "resources",
                resourceService.searchByTitle(keyword)
        );

        model.addAttribute("keyword", keyword);

        return "resources";
    }

    // Search resources by subject
    @GetMapping("/search/subject")
    public String searchBySubject(
            @RequestParam("subject") String subject,
            Model model) {

        model.addAttribute(
                "resources",
                resourceService.searchBySubject(subject)
        );

        model.addAttribute("subject", subject);

        return "resources";
    }

    // Filter resources by category
    @GetMapping("/resources/category")
    public String filterByCategory(
            @RequestParam("category") String category,
            Model model) {

        model.addAttribute(
                "resources",
                resourceService.getResourcesByCategory(category)
        );

        model.addAttribute("selectedCategory", category);

        return "resources";
    }

    // Filter resources by semester
    @GetMapping("/resources/semester")
    public String filterBySemester(
            @RequestParam("semester") String semester,
            Model model) {

        model.addAttribute(
                "resources",
                resourceService.getResourcesBySemester(semester)
        );

        model.addAttribute("selectedSemester", semester);

        return "resources";
    }

}
