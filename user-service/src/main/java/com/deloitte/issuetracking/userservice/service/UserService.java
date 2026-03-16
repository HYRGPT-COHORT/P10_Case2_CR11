package com.deloitte.issuetracking.userservice.service;

import com.deloitte.issuetracking.userservice.dto.*;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public interface UserService {

    Optional<UserDTO> signUp(SignUpDTO signUpDTO);

    Optional<UserDTO> login(LoginDTO loginDTO);

    List<UserDTO> getAllUsers();

    Optional<UserDTO> getUserById(Integer userId);

    Optional<UserDTO> getUserByName(String name);
    
    /**
     * Returns all issues assigned to the given user by calling issue-service.
     * Used by GET /api/users/{userId}/issues.
     */
    List<IssueViewDTO> getIssuesByUserId(Integer userId);

    /**
     * Resolves the email to a userId via the local repository, then
     * fetches assigned issues from issue-service.
     * Used by GET /api/users/email/{email}/issues.
     */
    List<IssueViewDTO> getIssuesByEmail(String email);
}
