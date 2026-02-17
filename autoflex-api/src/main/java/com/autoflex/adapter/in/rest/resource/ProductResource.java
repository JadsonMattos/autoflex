package com.autoflex.adapter.in.rest.resource;

import com.autoflex.adapter.in.rest.dto.ProductRequest;
import com.autoflex.adapter.in.rest.dto.ProductResponse;
import com.autoflex.domain.model.Product;
import com.autoflex.domain.port.in.ProductUseCase;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.List;

@Path("/api/products")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class ProductResource {

    @Inject
    ProductUseCase productUseCase;

    @GET
    public List<ProductResponse> findAll() {
        return productUseCase.findAll().stream()
                .map(ProductResponse::fromDomain)
                .toList();
    }

    @GET
    @Path("/{id}")
    public ProductResponse findById(@PathParam("id") Long id) {
        return ProductResponse.fromDomain(productUseCase.findById(id));
    }

    @POST
    public Response create(@Valid ProductRequest request) {
        Product product = new Product(null, request.getName(), request.getValue());
        Product created = productUseCase.create(product);
        return Response.status(Response.Status.CREATED)
                .entity(ProductResponse.fromDomain(created))
                .build();
    }

    @PUT
    @Path("/{id}")
    public ProductResponse update(@PathParam("id") Long id, @Valid ProductRequest request) {
        Product product = new Product(null, request.getName(), request.getValue());
        return ProductResponse.fromDomain(productUseCase.update(id, product));
    }

    @DELETE
    @Path("/{id}")
    public Response delete(@PathParam("id") Long id) {
        productUseCase.delete(id);
        return Response.noContent().build();
    }
}
