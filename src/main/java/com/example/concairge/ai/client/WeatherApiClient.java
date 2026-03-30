package com.example.concairge.ai.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Map;

@FeignClient(
        name = "weather-api",
        url = "${app.weather.api.url:https://weather.visualcrossing.com}",
        configuration = WeatherApiClientConfig.class
)
public interface WeatherApiClient {

    @GetMapping("/VisualCrossingWebServices/rest/services/timeline/{location}/{startDate}/{endDate}")
    Map<String, Object> getWeatherTimeline(
            @PathVariable("location") String location,
            @PathVariable("startDate") String startDate,
            @PathVariable("endDate") String endDate,
            @RequestParam("key") String apiKey,
            @RequestParam(value = "unitGroup", defaultValue = "us") String unitGroup,
            @RequestParam(value = "include", defaultValue = "days") String include
    );
}
