
package com.academic.resourcehub;

import com.academic.resourcehub.service.ResourceService;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class MyUploadsController {

    private final ResourceService resourceService;

    public MyUploadsController(ResourceService resourceService) {
        this.resourceService = resourceService;
    }

    @GetMapping("/my-uploads")
    public String showMyUploads(
            Authentication authentication,
            Model model) {

        model.addAttribute(
                "myResources",
                resourceService.getMyUploads(authentication.getName())
        );

        return "my-uploads";
    }
}
