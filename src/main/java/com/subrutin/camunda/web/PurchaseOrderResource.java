package com.subrutin.camunda.web;

import java.util.List;

import com.subrutin.camunda.dto.CompleteTaskRequestDTO;
import com.subrutin.camunda.dto.CreatePurchaseOrderRequestDTO;
import com.subrutin.camunda.dto.PurchaseOrderResponseDTO;
import com.subrutin.camunda.dto.PurchaseOrderStatusResponseDTO;
import com.subrutin.camunda.dto.TaskResponseDTO;
import com.subrutin.camunda.service.PurchaseOrderService;

import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/v1/purchase-orders")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class PurchaseOrderResource {

    private final PurchaseOrderService purchaseOrderService;

    public PurchaseOrderResource(PurchaseOrderService purchaseOrderService) {
        this.purchaseOrderService = purchaseOrderService;
    }

    @POST
    public Response createPurchaseOrder(@Valid CreatePurchaseOrderRequestDTO request) {
        PurchaseOrderResponseDTO response = purchaseOrderService.createPurchaseOrder(request);
        return Response.status(Response.Status.CREATED).entity(response).build();
    }

    @GET
    @Path("/tasks/{assignee}")
    public Response getTasksByAssignee(@PathParam("assignee") String assignee) {
        List<TaskResponseDTO> tasks = purchaseOrderService.getTasksByAssignee(assignee);
        return Response.ok(tasks).build();
    }

    @GET
    @Path("/{poNumber}/status")
    public Response getPurchaseOrderStatus(@PathParam("poNumber") String poNumber) {
        PurchaseOrderStatusResponseDTO status = purchaseOrderService.getPurchaseOrderStatus(poNumber);
        return Response.ok(status).build();
    }

    @POST
    @Path("/tasks/{taskId}/complete")
    public Response completeTask(
            @PathParam("taskId") String taskId,
            @Valid CompleteTaskRequestDTO request) {
        purchaseOrderService.completeTask(taskId, request);
        return Response.ok().build();
    }
}
