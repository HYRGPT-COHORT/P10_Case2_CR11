package com.deloitte.issuetracking.issueservice;

import com.deloitte.issuetracking.issueservice.controller.*;
import com.deloitte.issuetracking.issueservice.exception.*;
import com.deloitte.issuetracking.issueservice.repository.IssueRepository;
import com.deloitte.issuetracking.issueservice.service.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.*;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import java.util.Optional;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = IssueController.class)
@Import(GlobalExceptionHandler.class)
class IssueControllerWebMvcTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private IssueService issueService;
    
    @MockitoBean
    private IssueRepository issueRepository;

    @Test
    void createIssue_missingSummary_returns400WithFieldError() throws Exception {
        mockMvc.perform(post("/api/issues")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                          \"description\": \"desc\",
                          \"project\": 1,
                          \"createdBy\": 10,
                          \"priority\": \"HIGH\",
                          \"type\": \"BUG\"
                        }
                        """))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.errors.summary").value("Summary is required"));
    }

    @Test
    void createIssue_invalidEnumValue_returns400AndNoErrorsMap() throws Exception {
        mockMvc.perform(post("/api/issues")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                          \"summary\": \"My issue\",
                          \"project\": 1,
                          \"createdBy\": 10,
                          \"priority\": \"SUPERHIGH\",
                          \"type\": \"BUG\"
                        }
                        """))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.errors").doesNotExist())
                .andExpect(jsonPath("$.message").isNotEmpty());
    }

    @Test
    void getIssueById_notFound_returns404() throws Exception {
        when(issueService.getIssueById(99)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/issues/99"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").value("Issue not found with id: '99'"));
    }
}
