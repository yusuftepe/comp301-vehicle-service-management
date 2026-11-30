package edu.yeditepe.comp301.vehicle.client;

import edu.yeditepe.comp301.vehicle.error.*;
import org.springframework.stereotype.Component;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.client.*;
import org.springframework.http.HttpStatusCode;
import java.math.BigDecimal;

@Component
public class PartsInventoryClient {
    private final RestClient client;
    public PartsInventoryClient(RestClient.Builder builder, @Value("${parts.inventory.base-url}") String url) { client = builder.baseUrl(url).build(); }

    public PartResponse getPart(Long id) {
        try { return client.get().uri("/api/parts/{id}", id).retrieve().body(PartResponse.class); }
        catch (HttpClientErrorException.NotFound e) { throw new NotFoundException("Part " + id + " was not found"); }
        catch (RestClientException e) { throw new InventoryUnavailableException("Parts Inventory Service is unavailable"); }
    }

    public AvailabilityResponse checkAvailability(Long id, Integer quantity) {
        try { return client.get().uri(uri -> uri.path("/api/parts/{id}/availability").queryParam("quantity", quantity).build(id)).retrieve().body(AvailabilityResponse.class); }
        catch (HttpClientErrorException.NotFound e) { throw new NotFoundException("Part " + id + " was not found"); }
        catch (RestClientException e) { throw new InventoryUnavailableException("Parts Inventory Service is unavailable"); }
    }
    public record PartResponse(Long id, String partName, BigDecimal unitPrice, int availableQuantity) { }
    public record AvailabilityResponse(Long partId, int requestedQuantity, int availableQuantity, boolean available) { }
}
