package edu.yeditepe.comp301.vehicle.client;

import org.springframework.stereotype.Component;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.web.client.*;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;

@Component
public class PartsInventoryClient {
    private final RestClient client;

    public PartsInventoryClient(RestClient.Builder builder, @Value("${parts.inventory.base-url}") String url) {
        client = builder.baseUrl(url).build();
    }

    public PartResponse getPart(Long id) {
        return get("/api/parts/{id}", PartResponse.class, id);
    }

    public AvailabilityResponse checkAvailability(Long id, int quantity) {
        return get("/api/parts/{id}/availability?quantity={quantity}", AvailabilityResponse.class, id, quantity);
    }

    private <T> T get(String path, Class<T> type, Object... args) {
        try {
            T result = client.get().uri(path, args).retrieve().body(type);
            if (result == null)
                throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Empty inventory response");
            return result;
        } catch (RestClientResponseException e) {
            if (e.getStatusCode().value() == 404)
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Part not found: " + args[0]);
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Parts Inventory Service unavailable", e);
        } catch (RestClientException e) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Parts Inventory Service unavailable", e);
        }
    }

    public record PartResponse(Long id, String partName, BigDecimal unitPrice, int availableQuantity) {
    }

    public record AvailabilityResponse(Long partId, int requestedQuantity, int availableQuantity, boolean available) {
    }
}
