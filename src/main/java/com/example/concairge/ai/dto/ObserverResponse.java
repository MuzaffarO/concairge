package com.example.concairge.ai.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ObserverResponse {
    private String areaSummary;
    private WeatherInfo weatherInfo;
    private List<String> sightsToVisit;
    private String publicInfo;
    private String crimeLevel;
    private Boolean cached;
}
