package com.deloitte.issuetracking.issueservice.dto;

import com.deloitte.issuetracking.issueservice.enums.*;
import java.time.LocalDate;

public record IssueDTO(
		
		 Integer id,

         String summary,

         String description,

         Integer project,

         Integer assignee,

         Integer createdBy,

         LocalDate createdOn,

         LocalDate lastUpdated,

         Priority priority,

         Status status,

         IssueType type,

         String sprint,

         Integer storyPoint,

         String tags){

}