package com.deloitte.issuetracking.userservice.model;

import com.deloitte.issuetracking.userservice.enums.*;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "user")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "user_id")
    private Integer userId;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String password;

    @Column(name = "profile")
    private String profileImage;

    /**
     * Role of the user: PROJECT_OWNER or ASSIGNEE.
     * Stored as a VARCHAR using the enum label (e.g. "project owner").
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "role", nullable = false, length = 50)
    private Role role;
}
