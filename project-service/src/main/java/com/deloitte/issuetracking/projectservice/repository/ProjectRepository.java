package com.deloitte.issuetracking.projectservice.repository;

import com.deloitte.issuetracking.projectservice.model.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProjectRepository extends JpaRepository<Project, Integer> {

    List<Project> findByProjectOwner(Integer ownerId);

    Optional<Project> findByProjectName(String projectName);
}
