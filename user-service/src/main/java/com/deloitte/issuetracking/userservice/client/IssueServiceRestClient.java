package com.deloitte.issuetracking.userservice.client;


import com.deloitte.issuetracking.userservice.dto.*;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import java.util.Collections;
import java.util.List;

/**
 * RestTemplate-based client for calling the issue-service.
 * <p>
 * The injected {@link RestTemplate} is load-balanced via Eureka,
 * so the base URL uses the logical service name {@code issue-service}.
 * All calls are treated as best-effort — a failure returns an empty list
 * rather than propagating a 5xx to the caller.
 */
@Component
@RequiredArgsConstructor
public class IssueServiceRestClient {

    private static final Logger log = LoggerFactory.getLogger(IssueServiceRestClient.class);

    /**
     * Base URL uses the Eureka service name resolved by the load-balanced
     * RestTemplate.
     */
    private static final String ISSUE_SERVICE_BASE = "http://issue-service";

    private final RestTemplate restTemplate;

    /**
     * Fetch all issues assigned to a specific user (assignee).
     *
     * @param userId the user ID to look up in issue-service
     * @return list of issue maps, or empty list if the call fails
     */
    public List<IssueViewDTO> getIssuesByAssigneeId(Integer userId) {
        String url = ISSUE_SERVICE_BASE + "/api/issues/assignee/" + userId;
        log.info("RestTemplate → GET {}", url);
        try {
            List<IssueViewDTO> result = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    null,
                    new ParameterizedTypeReference<List<IssueViewDTO>>() {
                    }).getBody();
            return result != null ? result : Collections.emptyList();
        } catch (HttpClientErrorException.NotFound ex) {
            log.warn("issue-service returned 404 for assigneeId={}: {}", userId, ex.getMessage());
            return Collections.emptyList();
        } catch (Exception ex) {
            log.error("Failed to fetch issues for assigneeId={} from issue-service: {}", userId, ex.getMessage());
            return Collections.emptyList();
        }
    }
}
