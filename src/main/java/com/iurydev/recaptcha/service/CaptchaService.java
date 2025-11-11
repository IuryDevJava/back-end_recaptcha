package com.iurydev.recaptcha.service;

import com.iurydev.recaptcha.dto.CaptchaResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.Collections;
import java.util.List;
import java.util.Map;

@Service
public class CaptchaService {

    @Value("${google.project-id}")
    private String projectId;

    @Value("${google.api-key}")
    private String apiKey;

    @Value("${google.recaptcha.site-key}")
    private String siteKey;

    public CaptchaResponse validateCaptcha(String token) {

        RestTemplate restTemplate = new RestTemplate();

        String url = String.format(
                "https://recaptchaenterprise.googleapis.com/v1/projects/%s/assessments?key=%s",
                projectId, apiKey
        );

        Map<String, Object> body = Map.of(
                "event", Map.of(
                        "token", token,
                        "siteKey", siteKey,
                        "expectedAction", "submit"
                )
        );

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<Map<String, Object>> requestEntity = new HttpEntity<>(body, headers);

        try {
            ResponseEntity<Map> response = restTemplate.exchange(
                    url, HttpMethod.POST, requestEntity, Map.class
            );

            Map<String, Object> data = response.getBody();
            Map<String, Object> risk = data != null && data.get("riskAnalysis") instanceof Map
                    ? (Map<String, Object>) data.get("riskAnalysis")
                    : null;

            // score como Double (caixa) de forma segura
            Double score = 0.0;
            if (risk != null && risk.get("score") instanceof Number) {
                score = ((Number) risk.get("score")).doubleValue();
            }

            // reasons como List<String> com cast seguro e fallback tipado
            List<String> reasons;
            if (risk != null && risk.get("reasons") instanceof java.util.List) {
                @SuppressWarnings("unchecked")
                List<String> casted = (List<String>) risk.get("reasons");
                reasons = casted;
            } else {
                reasons = Collections.<String>emptyList();
            }

            double threshold = 0.5;

            if (score >= threshold) {
                return new CaptchaResponse(true, score, reasons, null, null);
            } else {
                return new CaptchaResponse(false, score, reasons, "Interação suspeita, possível bot.", null);
            }

        } catch (Exception e) {
            return new CaptchaResponse(false, 0.0, Collections.<String>emptyList(), null, e.getMessage());
        }
    }
}
