package com.example.concairge.scraper.client;

import com.example.concairge.scraper.dto.ScrapedApartmentDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.springframework.stereotype.Component;

import java.net.URI;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
@RequiredArgsConstructor
@Slf4j
public class ScraperClient {

    public List<ScrapedApartmentDto> scrapeApartments(String url, String sourceName) {
        try {
            log.info("Scraping apartments from URL: {}", url);

            Document doc = Jsoup.connect(url)
                    .userAgent("Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36")
                    .timeout(30000)
                    .get();

            List<ScrapedApartmentDto> apartments = new ArrayList<>();

            // Generic scraping logic that attempts to find apartment listings
            Elements listingCards = doc.select(".listing, .apartment-card, .property-card, [class*='listing'], [data-listing-id]");

            if (listingCards.isEmpty()) {
                log.warn("No listings found with common selectors, trying alternative approach");
                // Fallback to finding articles or divs that might contain listings
                listingCards = doc.select("article, div[class*='card']");
            }

            log.info("Found {} potential listing elements", listingCards.size());

            for (Element card : listingCards) {
                try {
                    ScrapedApartmentDto apartment = parseListingCard(card, url, sourceName);
                    if (apartment != null && isValidApartment(apartment)) {
                        apartments.add(apartment);
                    }
                } catch (Exception e) {
                    log.debug("Error parsing individual listing", e);
                }
            }

            log.info("Successfully scraped {} apartments from {}", apartments.size(), url);
            return apartments;

        } catch (Exception e) {
            if (isDemoSource(url)) {
                log.warn("Could not scrape demo source URL {}, returning fallback demo apartments. Cause: {}", url, e.getMessage());
                return buildDemoApartments(url, sourceName);
            }
            log.error("Error scraping apartments from URL: {}", url, e);
            throw new RuntimeException("Failed to scrape apartments: " + e.getMessage(), e);
        }
    }

    private boolean isDemoSource(String url) {
        try {
            URI uri = URI.create(url);
            String host = uri.getHost();
            return host != null && host.equalsIgnoreCase("example.com");
        } catch (Exception ignored) {
            return url != null && url.toLowerCase().contains("example.com");
        }
    }

    private List<ScrapedApartmentDto> buildDemoApartments(String sourceUrl, String sourceName) {
        List<ScrapedApartmentDto> demo = new ArrayList<>();

        demo.add(ScrapedApartmentDto.builder()
                .externalId(sourceName + "_demo_1")
                .title("Demo Apartment Downtown")
                .description("Demo import fallback listing for local testing")
                .address("123 Main St")
                .city("New York")
                .state("NY")
                .zipCode("10001")
                .country("USA")
                .pricePerMonth(BigDecimal.valueOf(2500))
                .bedrooms(2)
                .bathrooms(1)
                .squareFeet(850)
                .imageUrls(List.of("https://images.example.com/apartment-demo-1.jpg"))
                .sourceUrl(sourceUrl)
                .build());

        demo.add(ScrapedApartmentDto.builder()
                .externalId(sourceName + "_demo_2")
                .title("Demo Apartment Midtown")
                .description("Second demo import fallback listing for local testing")
                .address("456 Park Ave")
                .city("New York")
                .state("NY")
                .zipCode("10022")
                .country("USA")
                .pricePerMonth(BigDecimal.valueOf(3200))
                .bedrooms(1)
                .bathrooms(1)
                .squareFeet(700)
                .imageUrls(List.of("https://images.example.com/apartment-demo-2.jpg"))
                .sourceUrl(sourceUrl)
                .build());

        return demo;
    }

    private ScrapedApartmentDto parseListingCard(Element card, String sourceUrl, String sourceName) {
        try {
            // Extract external ID
            String externalId = card.attr("data-listing-id");
            if (externalId.isEmpty()) {
                externalId = card.attr("id");
            }
            if (externalId.isEmpty()) {
                externalId = String.valueOf(card.hashCode());
            }

            // Extract title
            String title = extractText(card, "h2, h3, .title, [class*='title']");
            if (title.isEmpty()) {
                return null;
            }

            // Extract description
            String description = extractText(card, ".description, p, [class*='description']");

            // Extract address
            String address = extractText(card, ".address, [class*='address'], [itemprop='address']");

            // Extract price
            String priceText = extractText(card, ".price, [class*='price']");
            BigDecimal price = extractPrice(priceText);

            // Extract bedrooms
            String bedroomsText = extractText(card, "[class*='bed'], [class*='bedroom']");
            Integer bedrooms = extractNumber(bedroomsText);

            // Extract bathrooms
            String bathroomsText = extractText(card, "[class*='bath']");
            Integer bathrooms = extractNumber(bathroomsText);

            // Extract square feet
            String sqftText = extractText(card, "[class*='sqft'], [class*='square']");
            Integer squareFeet = extractNumber(sqftText);

            // Extract images
            List<String> imageUrls = new ArrayList<>();
            Elements images = card.select("img");
            for (Element img : images) {
                String imgUrl = img.attr("src");
                if (imgUrl.isEmpty()) {
                    imgUrl = img.attr("data-src");
                }
                if (!imgUrl.isEmpty()) {
                    imageUrls.add(imgUrl);
                }
            }

            return ScrapedApartmentDto.builder()
                    .externalId(sourceName + "_" + externalId)
                    .title(title)
                    .description(description)
                    .address(address)
                    .city("New York") // Default for demo
                    .state("NY")
                    .zipCode("")
                    .country("USA")
                    .pricePerMonth(price)
                    .bedrooms(bedrooms != null ? bedrooms : 1)
                    .bathrooms(bathrooms != null ? bathrooms : 1)
                    .squareFeet(squareFeet)
                    .imageUrls(imageUrls)
                    .sourceUrl(sourceUrl)
                    .build();

        } catch (Exception e) {
            log.debug("Error parsing listing card", e);
            return null;
        }
    }

    private String extractText(Element element, String cssQuery) {
        Elements elements = element.select(cssQuery);
        if (!elements.isEmpty()) {
            return elements.first().text().trim();
        }
        return "";
    }

    private BigDecimal extractPrice(String priceText) {
        try {
            Pattern pattern = Pattern.compile("\\d+[,\\d]*");
            Matcher matcher = pattern.matcher(priceText);
            if (matcher.find()) {
                String numberStr = matcher.group().replace(",", "");
                return new BigDecimal(numberStr);
            }
        } catch (Exception e) {
            log.debug("Could not extract price from: {}", priceText);
        }
        return BigDecimal.valueOf(1000); // Default price
    }

    private Integer extractNumber(String text) {
        try {
            Pattern pattern = Pattern.compile("\\d+");
            Matcher matcher = pattern.matcher(text);
            if (matcher.find()) {
                return Integer.parseInt(matcher.group());
            }
        } catch (Exception e) {
            log.debug("Could not extract number from: {}", text);
        }
        return null;
    }

    private boolean isValidApartment(ScrapedApartmentDto apartment) {
        return apartment.getTitle() != null && !apartment.getTitle().isEmpty()
                && apartment.getPricePerMonth() != null
                && apartment.getPricePerMonth().compareTo(BigDecimal.ZERO) > 0;
    }
}
