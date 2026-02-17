package com.autoflex.adapter.in.rest.resource;

import com.autoflex.adapter.in.rest.dto.ProductionSuggestionResponse;
import com.autoflex.domain.port.in.ProductionSuggestionUseCase;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

@Path("/api/production/suggestion")
@Produces(MediaType.APPLICATION_JSON)
public class ProductionSuggestionResource {

    @Inject
    ProductionSuggestionUseCase productionSuggestionUseCase;

    @GET
    public ProductionSuggestionResponse getSuggestion() {
        return ProductionSuggestionResponse.fromDomain(
                productionSuggestionUseCase.calculateSuggestion());
    }
}
