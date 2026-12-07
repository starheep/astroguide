
package com.astroguide.backend.birthprofile;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.util.UriComponentsBuilder;

import java.math.BigDecimal;
import java.net.URI;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class GeocodingService {

    private final RestClient restClient;

    private final Map<String, Coordinates> cache =
            new ConcurrentHashMap<>();

    private long lastRequestTime = 0;

    public GeocodingService() {
        this.restClient = RestClient.builder()
                .baseUrl("https://nominatim.openstreetmap.org")
                .defaultHeader(
                        "User-Agent",
                        "AstroGuide/1.0 (birthplace coordinate lookup)"
                )
                .build();
    }

    public synchronized Coordinates findCoordinates(
            String city,
            String country) {

        String searchQuery = city.trim() + ", " + country.trim();

        String cacheKey = searchQuery.toLowerCase();

        Coordinates cachedCoordinates = cache.get(cacheKey);

        if (cachedCoordinates != null) {
            return cachedCoordinates;
        }

        waitForRequestSlot();

        URI uri = UriComponentsBuilder
                .fromPath("/search")
                .queryParam("q", searchQuery)
                .queryParam("format", "jsonv2")
                .queryParam("limit", 1)
                .encode()
                .build()
                .toUri();

        lastRequestTime = System.currentTimeMillis();

        NominatimResult[] results = restClient.get()
                .uri(uri)
                .retrieve()
                .body(NominatimResult[].class);

        if (results == null || results.length == 0) {
            throw new IllegalArgumentException(
                    "We couldn't find coordinates for "
                            + searchQuery
                            + ". Please check the birthplace city and country."
            );
        }

        NominatimResult result = results[0];

        Coordinates coordinates = new Coordinates(
                new BigDecimal(result.lat()),
                new BigDecimal(result.lon())
        );

        cache.put(cacheKey, coordinates);

        return coordinates;
    }

    private void waitForRequestSlot() {

        long elapsed = System.currentTimeMillis() - lastRequestTime;

        long remaining = 1000 - elapsed;

        if (remaining > 0) {
            try {
                Thread.sleep(remaining);
            } catch (InterruptedException exception) {
                Thread.currentThread().interrupt();

                throw new IllegalStateException(
                        "Birthplace lookup was interrupted.",
                        exception
                );
            }
        }
    }

    public record Coordinates(
            BigDecimal latitude,
            BigDecimal longitude
    ) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    private record NominatimResult(
            String lat,
            String lon
    ) {}
}
