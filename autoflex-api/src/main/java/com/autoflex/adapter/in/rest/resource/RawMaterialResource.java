package com.autoflex.adapter.in.rest.resource;

import com.autoflex.adapter.in.rest.dto.RawMaterialRequest;
import com.autoflex.adapter.in.rest.dto.RawMaterialResponse;
import com.autoflex.domain.model.RawMaterial;
import com.autoflex.domain.port.in.RawMaterialUseCase;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.List;

@Path("/api/raw-materials")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class RawMaterialResource {

    @Inject
    RawMaterialUseCase rawMaterialUseCase;

    @GET
    public List<RawMaterialResponse> findAll() {
        return rawMaterialUseCase.findAll().stream()
                .map(RawMaterialResponse::fromDomain)
                .toList();
    }

    @GET
    @Path("/{id}")
    public RawMaterialResponse findById(@PathParam("id") Long id) {
        return RawMaterialResponse.fromDomain(rawMaterialUseCase.findById(id));
    }

    @POST
    public Response create(@Valid RawMaterialRequest request) {
        RawMaterial rawMaterial = new RawMaterial(null, request.getName(), request.getStockQuantity());
        RawMaterial created = rawMaterialUseCase.create(rawMaterial);
        return Response.status(Response.Status.CREATED)
                .entity(RawMaterialResponse.fromDomain(created))
                .build();
    }

    @PUT
    @Path("/{id}")
    public RawMaterialResponse update(@PathParam("id") Long id, @Valid RawMaterialRequest request) {
        RawMaterial rawMaterial = new RawMaterial(null, request.getName(), request.getStockQuantity());
        return RawMaterialResponse.fromDomain(rawMaterialUseCase.update(id, rawMaterial));
    }

    @DELETE
    @Path("/{id}")
    public Response delete(@PathParam("id") Long id) {
        rawMaterialUseCase.delete(id);
        return Response.noContent().build();
    }
}
