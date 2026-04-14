package com.example.concairge.ai.service;

import com.example.concairge.ai.cache.AiCacheService;
import com.example.concairge.ai.client.OpenStreetMapClient;
import com.example.concairge.ai.client.WeatherApiClient;
import com.example.concairge.ai.dto.ObserverResponse;
import com.example.concairge.ai.dto.WeatherData;
import com.example.concairge.ai.dto.WeatherInfo;
import com.example.concairge.apartment.entity.Apartment;
import com.example.concairge.apartment.repository.ApartmentRepository;
import com.example.concairge.common.exception.NotFoundException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ObserverService {

    private final ApartmentRepository apartmentRepository;
    private final WeatherApiClient weatherApiClient;
    private final OpenStreetMapClient openStreetMapClient;
    private final AiProviderService aiProviderService;
    private final PromptTemplateFactory promptTemplateFactory;
    private final AiCacheService aiCacheService;
    private final ObjectMapper objectMapper;

    @Value("${app.weather.api.key:}")
    private String weatherApiKey;

    public ObserverResponse buildObserverResponse(Long apartmentId, LocalDate startDate, LocalDate endDate) {
        log.info("Building observer response for apartment: {}", apartmentId);

        // Check cache first
        String cacheKey = generateCacheKey(apartmentId, startDate, endDate);
        Optional<ObserverResponse> cached = aiCacheService.getCachedResponse(cacheKey, ObserverResponse.class);
        if (cached.isPresent()) {
            ObserverResponse response = cached.get();
            response.setCached(true);
            return response;
        }

        // Fetch apartment
        Apartment apartment = apartmentRepository.findById(apartmentId)
                .orElseThrow(() -> new NotFoundException("Apartment not found: " + apartmentId));

        // Fetch weather data
        Map<String, Object> weatherData = fetchWeatherData(apartment, startDate, endDate);

        // Fetch location data
        Map<String, Object> locationData = fetchLocationData(apartment);

        // Generate AI response
        String prompt = promptTemplateFactory.generateObserverPrompt(apartment, weatherData, locationData);
        String aiResponse = aiProviderService.generateResponse(prompt);

        // Parse AI response
        ObserverResponse response = parseObserverResponse(aiResponse, weatherData);
        response.setCached(false);

        // Cache the response
        Map<String, Object> requestPayload = Map.of(
                "apartmentId", apartmentId,
                "startDate", startDate.toString(),
                "endDate", endDate.toString()
        );
        aiCacheService.cacheResponse(cacheKey, "OBSERVER", requestPayload, response);

        log.info("Successfully built observer response for apartment: {}", apartmentId);
        return response;
    }

    private Map<String, Object> fetchWeatherData(Apartment apartment, LocalDate startDate, LocalDate endDate) {
        try {
            if (weatherApiKey == null || weatherApiKey.isEmpty()) {
                log.warn("Weather API key not configured, skipping weather fetch");
                return Collections.emptyMap();
            }

            String location = apartment.getLatitude() != null && apartment.getLongitude() != null
                    ? apartment.getLatitude() + "," + apartment.getLongitude()
                    : apartment.getCity() + "," + apartment.getState();

            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
            String start = startDate.format(formatter);
            String end = endDate.format(formatter);

            Map<String, Object> weatherResponse = weatherApiClient.getWeatherTimeline(
                    location, start, end, weatherApiKey, "us", "days"
            );

            log.info("Successfully fetched weather data for location: {}", location);
            return weatherResponse;

        } catch (Exception e) {
            log.error("Error fetching weather data", e);
            return Collections.emptyMap();
        }
    }

    private Map<String, Object> fetchLocationData(Apartment apartment) {
        try {
            if (apartment.getLatitude() == null || apartment.getLongitude() == null) {
                log.warn("Apartment coordinates not available, skipping location fetch");
                return Collections.emptyMap();
            }

            Map<String, Object> locationResponse = openStreetMapClient.reverseGeocode(
                    apartment.getLatitude().toString(),
                    apartment.getLongitude().toString(),
                    "json", 18, 1
            );

            log.info("Successfully fetched location data for coordinates: {},{}", 
                    apartment.getLatitude(), apartment.getLongitude());
            return locationResponse;

        } catch (Exception e) {
            log.error("Error fetching location data", e);
            return Collections.emptyMap();
        }
    }

    private ObserverResponse parseObserverResponse(String aiResponse, Map<String, Object> weatherData) {
        if (aiResponse == null || aiResponse.isBlank()) {
            log.warn("AI response is empty, using fallback observer response");
            return createFallbackResponse("Observer summary is currently unavailable.", weatherData);
        }

        String trimmed = aiResponse.trim();
        if (!looksLikeJsonObject(trimmed)) {
            log.info("AI response is not JSON, using fallback observer response");
            return createFallbackResponse(aiResponse, weatherData);
        }

        try {
            // Try to parse AI response as JSON
            Map<String, Object> parsed = objectMapper.readValue(trimmed, Map.class);

            List<String> sights = (List<String>) parsed.getOrDefault("sightsToVisit", 
                    Arrays.asList("Local parks", "Restaurants", "Shopping centers", "Cultural venues", "Entertainment"));

            WeatherInfo weatherInfo = WeatherInfo.builder()
                    .summary((String) parsed.getOrDefault("weatherSummary", "Weather information unavailable"))
                    .forecast(extractWeatherForecast(weatherData))
                    .build();

            return ObserverResponse.builder()
                    .areaSummary((String) parsed.getOrDefault("areaSummary", "A pleasant neighborhood with good amenities."))
                    .weatherInfo(weatherInfo)
                    .sightsToVisit(sights)
                    .publicInfo((String) parsed.getOrDefault("publicInfo", "Public transportation and amenities available in the area."))
                    .crimeLevel((String) parsed.getOrDefault("crimeLevel", "Medium"))
                    .cached(false)
                    .build();

        } catch (Exception e) {
            log.warn("Could not parse AI response as JSON, using fallback: {}", e.getMessage());
            return createFallbackResponse(aiResponse, weatherData);
        }
    }

    private boolean looksLikeJsonObject(String response) {
        return response.startsWith("{") && response.endsWith("}");
    }

    private List<WeatherData> extractWeatherForecast(Map<String, Object> weatherData) {
        try {
            if (weatherData == null || !weatherData.containsKey("days")) {
                return Collections.emptyList();
            }

            List<Map<String, Object>> days = (List<Map<String, Object>>) weatherData.get("days");
            return days.stream()
                    .limit(7)
                    .map(day -> WeatherData.builder()
                            .datetime((String) day.get("datetime"))
                            .temp(((Number) day.getOrDefault("temp", 70.0)).doubleValue())
                            .conditions((String) day.getOrDefault("conditions", "Clear"))
                            .description((String) day.getOrDefault("description", ""))
                            .build())
                    .collect(Collectors.toList());

        } catch (Exception e) {
            log.error("Error extracting weather forecast", e);
            return Collections.emptyList();
        }
    }

    private ObserverResponse createFallbackResponse(String aiResponse, Map<String, Object> weatherData) {
        WeatherInfo weatherInfo = WeatherInfo.builder()
                .summary("Weather information available upon request")
                .forecast(extractWeatherForecast(weatherData))
                .build();

        return ObserverResponse.builder()
                .areaSummary(aiResponse)
                .weatherInfo(weatherInfo)
                .sightsToVisit(Arrays.asList("Local parks", "Restaurants", "Shopping centers", "Museums", "Entertainment venues"))
                .publicInfo("Public transportation and local amenities information available.")
                .crimeLevel("Medium")
                .cached(false)
                .build();
    }

    private String generateCacheKey(Long apartmentId, LocalDate startDate, LocalDate endDate) {
        return String.format("observer_%d_%s_%s", apartmentId, startDate, endDate);
    }
}
