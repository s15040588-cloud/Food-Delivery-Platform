package com.food.delivery.order.adapter.in.web;

import com.food.delivery.order.application.usecase.OrderApplicationService;
import com.food.delivery.order.domain.port.in.OrderUseCasePort;
import com.food.delivery.order.shared.dto.OrderRequestDto;
import com.food.delivery.order.shared.dto.OrderResponseDto;
import com.food.delivery.order.shared.security.SecurityUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/orders")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
public class OrderController {
    private final OrderUseCasePort orderService;

    @PostMapping
    @Operation(summary = "Create new order")
    public ResponseEntity<OrderResponseDto> createOrder(@Valid @RequestBody OrderRequestDto request) {
        UUID userId = SecurityUtils.getCurrentUserId();
        OrderResponseDto response = orderService.placeOrder(userId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    @Operation(summary = "List orders")
    public Page<OrderResponseDto> listOrders(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        UUID userId = SecurityUtils.getCurrentUserId();
        boolean isAdmin = SecurityUtils.hasRole("ADMIN");
        return orderService.listOrders(userId, isAdmin, PageRequest.of(page, size));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get order details")
    public OrderResponseDto getOrder(@PathVariable UUID id) {
        UUID userId = SecurityUtils.getCurrentUserId();
        boolean isAdmin = SecurityUtils.hasRole("ADMIN");
        return orderService.getOrder(userId, id, isAdmin);
    }

    @PutMapping("/{id}/status")
    @Operation(summary = "Update order status")
    public OrderResponseDto updateStatus(@PathVariable UUID id, @RequestBody StatusRequest status) {
        boolean isAdmin = SecurityUtils.hasRole("ADMIN");
        if (!isAdmin && !(SecurityUtils.hasRole("DELIVERY") && "OUT_FOR_DELIVERY".equals(status.getStatus()))) {
            throw new SecurityException("Not allowed");
        }
        return orderService.updateStatus(SecurityUtils.getCurrentUserId(), id, status.getStatus());
    }

    @GetMapping("/{id}/receipt")
    @Operation(summary = "Get order receipt PDF")
    public ResponseEntity<byte[]> getReceipt(@PathVariable UUID id) {
        UUID userId = SecurityUtils.getCurrentUserId();
        boolean isAdmin = SecurityUtils.hasRole("ADMIN");
        byte[] pdf = orderService.generateReceipt(userId, id, isAdmin);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDisposition(
                ContentDisposition.attachment()
                        .filename("receipt-" + id + ".pdf")
                        .build()
        );

        return new ResponseEntity<>(pdf, headers, HttpStatus.OK);
    }

    public static class StatusRequest {
        private String status;

        public String getStatus() {
            return status;
        }

        public void setStatus(String status) {
            this.status = status;
        }
    }
}