package com.gestion.transport.delivery.service;

import com.gestion.transport.common.exception.BusinessException;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

@Service
public class GeocodingService {
    
    private final RestTemplate restTemplate;
    private static final String NOMINATIM_URL = "https://nominatim.openstreetmap.org/search";

    public GeocodingService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public Coordinates geocode(String address) {
        if (address == null || address.trim().isEmpty()) {
            throw new BusinessException("Address cannot be empty");
        }

        String url = UriComponentsBuilder.fromUriString(NOMINATIM_URL)
                .queryParam("q", address)
                .queryParam("format", "json")
                .queryParam("limit", 1)
                .toUriString();

        HttpHeaders headers = new HttpHeaders();
        // Nominatim requires a valid User-Agent to prevent blocking
        headers.set(HttpHeaders.USER_AGENT, "TransportManagementService/1.0");
        HttpEntity<String> entity = new HttpEntity<>(headers);

        try {
            ResponseEntity<NominatimResponse[]> responseEntity = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    entity,
                    NominatimResponse[].class
            );

            NominatimResponse[] response = responseEntity.getBody();

            if (response == null || response.length == 0) {
                throw new BusinessException("Address not found or invalid: " + address);
            }

            return new Coordinates(
                    Double.parseDouble(response[0].getLat()),
                    Double.parseDouble(response[0].getLon())
            );
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            throw new BusinessException("Failed to geocode address: " + address + " - " + e.getMessage());
        }
    }

    public record Coordinates(Double lat, Double lon) {}

    // Internal DTO for parsing Nominatim JSON response
    private static class NominatimResponse {
        private String lat;
        private String lon;

        public String getLat() {
            return lat;
        }

        public void setLat(String lat) {
            this.lat = lat;
        }

        public String getLon() {
            return lon;
        }

        public void setLon(String lon) {
            this.lon = lon;
        }
    }
}
