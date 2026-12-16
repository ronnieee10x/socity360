package com.society360.controller;

import com.society360.dto.request.SimulatePaymentRequest;
import com.society360.dto.response.ApiResponse;
import com.society360.dto.response.PaymentReceiptDto;
import com.society360.service.FinanceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Simulated payment gateway endpoint strictly available in {@code dev} and {@code demo} profiles.
 * Disabled in {@code prod} so mock transactions cannot be invoked against live deployments.
 */
@RestController
@Profile({"dev", "demo"})
@RequestMapping("/api/v1/finance")
@Tag(name = "Simulated Payments (Dev/Demo Only)", description = "Mock payment workflow restricted to non-production profiles")
public class SimulatedPaymentController {

    private final FinanceService financeService;

    public SimulatedPaymentController(FinanceService financeService) {
        this.financeService = financeService;
    }

    @PostMapping("/payments/simulate")
    @PreAuthorize("hasAnyRole('FLAT_OWNER', 'TENANT')")
    @Operation(summary = "Execute simulated payment for an invoice via mock gateway (dev/demo only)")
    public ResponseEntity<ApiResponse<PaymentReceiptDto>> simulatePayment(
            @Valid @RequestBody SimulatePaymentRequest request) {
        PaymentReceiptDto receipt = financeService.simulatePayment(request);
        return ResponseEntity.ok(ApiResponse.success("Payment processed successfully", receipt));
    }
}
