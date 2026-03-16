package com.deloitte.issuetracking.projectservice.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.deloitte.issuetracking.projectservice.dto.UserViewDTO;

import java.util.Map;

/**
 * Feign client for inter-service communication with user-service.
 * Used by project-service to validate that a project owner exists before a project is created.  
 */
@FeignClient(name = "user-service")
public interface UserServiceClient {

    /**
     * @param userId the ID of the user to look up
     * @return user fields as a map
     */
    @GetMapping("/api/users/{userId}")
    UserViewDTO getUserById(@PathVariable Integer userId);
}

