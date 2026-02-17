package com.autoflex.adapter.in.rest.resource;

import com.autoflex.adapter.in.rest.dto.ProductRawMaterialRequest;
import com.autoflex.adapter.in.rest.dto.ProductRawMaterialResponse;
import com.autoflex.domain.model.ProductRawMaterial;
import com.autoflex.domain.port.in.ProductRawMaterialUseCase;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.List;

@Path("/api/products/{productId}/raw-materials")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class ProductRawMaterialResource {

    @Inject
    ProductRawMaterialUseCase productRawMaterialUseCase;

    @GET
    public List<ProductRawMaterialResponse> findByProductId(@PathParam("productId") Long productId) {
        return productRawMaterialUseCase.findByProductId(productId).stream()
                .map(ProductRawMaterialResponse::fromDomain)
                .toList();
    }

    @POST
    public Response addRawMaterial(@PathParam("productId") Long productId,
                                   @Valid ProductRawMaterialRequest request) {
        ProductRawMaterial prm = new ProductRawMaterial();
        prm.setRawMaterialId(request.getRawMaterialId());
        prm.setQuantityNeeded(request.getQuantityNeeded());

        ProductRawMaterial created = productRawMaterialUseCase.addRawMaterialToProduct(productId, prm);
        return Response.status(Response.Status.CREATED)
                .entity(ProductRawMaterialResponse.fromDomain(created))
                .build();
    }

    @PUT
    @Path("/{id}")
    public ProductRawMaterialResponse update(@PathParam("productId") Long productId,
                                              @PathParam("id") Long id,
                                              @Valid ProductRawMaterialRequest request) {
        ProductRawMaterial prm = new ProductRawMaterial();
        prm.setRawMaterialId(request.getRawMaterialId());
        prm.setQuantityNeeded(request.getQuantityNeeded());

        return ProductRawMaterialResponse.fromDomain(
                productRawMaterialUseCase.update(productId, id, prm));
    }

    @DELETE
    @Path("/{id}")
    public Response delete(@PathParam("productId") Long productId,
                           @PathParam("id") Long id) {
        productRawMaterialUseCase.delete(productId, id);
        return Response.noContent().build();
    }
}
