package com.alumni.searcher.client;

import com.alumni.searcher.dto.AlumniDto;
import com.alumni.searcher.exception.PhantomBusterException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class PhantomBusterClient {

    private static final Logger log = LoggerFactory.getLogger(PhantomBusterClient.class);
    private static final int MAX_POLL_ATTEMPTS = 30;
    private static final long POLL_INTERVAL_MS = 10_000;

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    @Value("${phantombuster.api.key}")
    private String apiKey;

    @Value("${phantombuster.agent.id}")
    private String agentId;

    @Value("${phantombuster.api.base-url}")
    private String baseUrl;

    public PhantomBusterClient(RestTemplate restTemplate, ObjectMapper objectMapper) {
        this.restTemplate = restTemplate;
        this.objectMapper = objectMapper;
    }

    public List<AlumniDto> searchAlumni(String university, String designation, String passoutYear) {
        try {
            String containerId = launchAgent(university, designation, passoutYear);
            return pollForResults(containerId);
        } catch (PhantomBusterException e) {
            throw e;
        } catch (Exception e) {
            throw new PhantomBusterException("Failed to search alumni via PhantomBuster", e);
        }
    }

    private String launchAgent(String university, String designation, String passoutYear) {
        String url = baseUrl + "/agents/launch";

        HttpHeaders headers = createHeaders();

        String searchQuery = buildSearchQuery(university, designation, passoutYear);

        Map<String, Object> argument = new HashMap<>();
        argument.put("search", searchQuery);
        argument.put("numberOfProfiles", 10);

        Map<String, Object> body = new HashMap<>();
        body.put("id", agentId);
        body.put("argument", argument);

        HttpEntity<Map<String, Object>> request = new HttpEntity<>(body, headers);

        try {
            ResponseEntity<JsonNode> response = restTemplate.exchange(
                    url, HttpMethod.POST, request, JsonNode.class);

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                String containerId = response.getBody().path("containerId").asText();
                if (containerId.isEmpty()) {
                    throw new PhantomBusterException("No containerId returned from PhantomBuster");
                }
                log.info("PhantomBuster agent launched with containerId: {}", containerId);
                return containerId;
            }
            throw new PhantomBusterException("Failed to launch PhantomBuster agent");
        } catch (RestClientException e) {
            throw new PhantomBusterException("Error communicating with PhantomBuster API", e);
        }
    }

    private List<AlumniDto> pollForResults(String containerId) {
        String url = baseUrl + "/containers/fetch?id=" + containerId;
        HttpHeaders headers = createHeaders();
        HttpEntity<Void> request = new HttpEntity<>(headers);

        for (int attempt = 0; attempt < MAX_POLL_ATTEMPTS; attempt++) {
            try {
                Thread.sleep(POLL_INTERVAL_MS);

                ResponseEntity<JsonNode> response = restTemplate.exchange(
                        url, HttpMethod.GET, request, JsonNode.class);

                if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                    String status = response.getBody().path("status").asText();

                    if ("finished".equalsIgnoreCase(status)) {
                        return parseResults(response.getBody());
                    } else if ("error".equalsIgnoreCase(status)) {
                        throw new PhantomBusterException("PhantomBuster agent execution failed");
                    }
                    log.info("Polling attempt {}/{} - status: {}", attempt + 1, MAX_POLL_ATTEMPTS, status);
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new PhantomBusterException("Polling interrupted", e);
            } catch (RestClientException e) {
                throw new PhantomBusterException("Error polling PhantomBuster results", e);
            }
        }
        throw new PhantomBusterException("Timed out waiting for PhantomBuster results");
    }

    private List<AlumniDto> parseResults(JsonNode responseBody) {
        List<AlumniDto> alumni = new ArrayList<>();
        try {
            JsonNode output = responseBody.path("output");
            if (output.isTextual()) {
                List<Map<String, Object>> profiles = objectMapper.readValue(
                        output.asText(), new TypeReference<>() {});

                for (Map<String, Object> profile : profiles) {
                    AlumniDto dto = AlumniDto.builder()
                            .name(getStringValue(profile, "name", "fullName"))
                            .currentRole(getStringValue(profile, "currentRole", "title", "headline"))
                            .university(getStringValue(profile, "university", "school"))
                            .location(getStringValue(profile, "location", "city"))
                            .linkedinHeadline(getStringValue(profile, "linkedinHeadline", "headline", "title"))
                            .passoutYear(parseYear(profile.get("passoutYear")))
                            .build();
                    alumni.add(dto);
                }
            }
        } catch (Exception e) {
            log.warn("Error parsing PhantomBuster results: {}", e.getMessage());
        }
        return alumni;
    }

    private String buildSearchQuery(String university, String designation, String passoutYear) {
        StringBuilder query = new StringBuilder();
        query.append(university).append(" ").append(designation);
        if (passoutYear != null && !passoutYear.isBlank()) {
            query.append(" ").append(passoutYear);
        }
        return query.toString();
    }

    private HttpHeaders createHeaders() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("X-Phantombuster-Key", apiKey);
        return headers;
    }

    private String getStringValue(Map<String, Object> map, String... keys) {
        for (String key : keys) {
            Object value = map.get(key);
            if (value != null && !value.toString().isBlank()) {
                return value.toString();
            }
        }
        return null;
    }

    private Integer parseYear(Object value) {
        if (value == null) return null;
        try {
            return Integer.parseInt(value.toString());
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
