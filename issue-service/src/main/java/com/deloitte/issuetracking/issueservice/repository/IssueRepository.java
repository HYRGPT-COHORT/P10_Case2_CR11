package com.deloitte.issuetracking.issueservice.repository;

import com.deloitte.issuetracking.issueservice.model.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface IssueRepository extends JpaRepository<Issue, Integer> {

    List<Issue> findByProject(Integer projectId);

    List<Issue> findByAssignee(Integer assigneeId);

    List<Issue> findByCreatedBy(Integer ownerId);

    /**
     * Bulk-delete all issues belonging to a project.
     * Called by project-service when a project is deleted.
     */
    void deleteByProject(Integer projectId);
}