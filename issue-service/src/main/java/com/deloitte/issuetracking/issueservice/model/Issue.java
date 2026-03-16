package com.deloitte.issuetracking.issueservice.model;

import com.deloitte.issuetracking.issueservice.enums.*;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;

@Entity
@Table(name = "issue")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Issue {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false)
    private String summary;

    @Column(columnDefinition = "TEXT")
    private String description;

    /** References project_id in project-service */

    @Column(name = "project", nullable = false)
    private Integer project;

    /** References user_id in user-service */

    @Column(name = "assignee")
    private Integer assignee;

    /** References user_id who created the issue */

    @Column(name = "created_by")
    private Integer createdBy;

    @Column(name = "created_on")
    private LocalDate createdOn;

    @Column(name = "last_updated")
    private LocalDate lastUpdated;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Priority priority;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Status status;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private IssueType type;

    private String sprint;

    @Column(name = "story_point")
    private Integer storyPoint;

    private String tags;

}
