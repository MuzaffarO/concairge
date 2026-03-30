package com.example.concairge.ai.service;

import com.example.concairge.apartment.entity.Apartment;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
@Slf4j
public class PromptTemplateFactory {

    public String generateObserverPrompt(Apartment apartment, Map<String, Object> weatherData,
                                        Map<String, Object> locationData) {
        StringBuilder prompt = new StringBuilder();
        prompt.append("You are ConciAIrge Observer, an AI assistant helping users understand apartments and their neighborhoods.\n\n");
        prompt.append("Analyze the following apartment and its location:\n\n");
        prompt.append("Apartment: ").append(apartment.getTitle()).append("\n");
        prompt.append("Address: ").append(apartment.getAddress()).append(", ")
              .append(apartment.getCity()).append(", ").append(apartment.getState()).append("\n");
        prompt.append("Price: $").append(apartment.getPricePerMonth()).append("/month\n");
        prompt.append("Bedrooms: ").append(apartment.getBedrooms()).append(", Bathrooms: ").append(apartment.getBathrooms()).append("\n\n");

        if (weatherData != null && !weatherData.isEmpty()) {
            prompt.append("Weather Information:\n");
            prompt.append(weatherData.toString()).append("\n\n");
        }

        if (locationData != null && !locationData.isEmpty()) {
            prompt.append("Location Information:\n");
            prompt.append(locationData.toString()).append("\n\n");
        }

        prompt.append("Please provide:\n");
        prompt.append("1. A brief area summary (2-3 sentences)\n");
        prompt.append("2. Weather summary for the next few days\n");
        prompt.append("3. Top 5 sights to visit nearby\n");
        prompt.append("4. Public transportation and amenities info\n");
        prompt.append("5. General crime level assessment (Low/Medium/High)\n\n");
        prompt.append("Format your response as JSON with keys: areaSummary, weatherSummary, sightsToVisit (array), publicInfo, crimeLevel");

        return prompt.toString();
    }

    public String generateChatPrompt(String question, Apartment apartment, String conversationHistory) {
        StringBuilder prompt = new StringBuilder();
        prompt.append("You are ConciAIrge Assistant, helping users with questions about apartments.\n\n");

        if (apartment != null) {
            prompt.append("Context - Apartment Details:\n");
            prompt.append("Title: ").append(apartment.getTitle()).append("\n");
            prompt.append("Address: ").append(apartment.getAddress()).append(", ")
                  .append(apartment.getCity()).append(", ").append(apartment.getState()).append("\n");
            prompt.append("Price: $").append(apartment.getPricePerMonth()).append("/month\n");
            prompt.append("Bedrooms: ").append(apartment.getBedrooms())
                  .append(", Bathrooms: ").append(apartment.getBathrooms()).append("\n");
            prompt.append("Description: ").append(apartment.getDescription()).append("\n\n");

            prompt.append("Amenities:\n");
            if (apartment.getFurnished()) prompt.append("- Furnished\n");
            if (apartment.getPetsAllowed()) prompt.append("- Pets Allowed\n");
            if (apartment.getParkingAvailable()) prompt.append("- Parking Available\n");
            if (apartment.getGymAvailable()) prompt.append("- Gym Available\n");
            if (apartment.getPoolAvailable()) prompt.append("- Pool Available\n");
            if (apartment.getLaundryAvailable()) prompt.append("- Laundry Available\n");
            prompt.append("\n");
        }

        if (conversationHistory != null && !conversationHistory.isEmpty()) {
            prompt.append("Previous Conversation:\n");
            prompt.append(conversationHistory).append("\n\n");
        }

        prompt.append("User Question: ").append(question).append("\n\n");
        prompt.append("Please provide a helpful, accurate, and friendly response. ");
        prompt.append("If the question is about the apartment, use the provided context. ");
        prompt.append("If you don't have enough information, be honest about it.");

        return prompt.toString();
    }

    public String generateChatSystemMessage() {
        return """
                You are ConciAIrge Assistant, an expert AI helping users with apartment rentals.
                You provide accurate, helpful, and friendly responses.
                You specialize in apartment features, rental processes, neighborhood information, and general housing questions.
                Always be professional, courteous, and honest. If you don't know something, admit it rather than guessing.
                """;
    }
}
