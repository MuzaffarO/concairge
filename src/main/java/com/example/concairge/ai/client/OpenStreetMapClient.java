package com.example.concairge.ai.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Map;

@FeignClient(
        name = "openstreetmap-api",
        url = "${app.osm.api.url:https://nominatim.openstreetmap.org}",
        configuration = OpenStreetMapClientConfig.class
)
public interface OpenStreetMapClient {

    @GetMapping("/reverse")
    Map<String, Object> reverseGeocode(
            @RequestParam("lat") String latitude,
            @RequestParam("lon") String longitude,
            @RequestParam(value = "format", defaultValue = "json") String format,
            @RequestParam(value = "zoom", defaultValue = "18") int zoom,
            @RequestParam(value = "addressdetails", defaultValue = "1") int addressDetails
    );

    @GetMapping("/search")
    Object search(
            @RequestParam("q") String query,
            @RequestParam(value = "format", defaultValue = "json") String format,
            @RequestParam(value = "limit", defaultValue = "1") int limit
    );
}
