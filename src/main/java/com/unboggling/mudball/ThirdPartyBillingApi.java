package com.unboggling.mudball;

import java.math.BigDecimal;
import java.util.Random;
import java.util.UUID;
import com.unboggling.mudball.ExternalBillingException;

/**
 * Simulated third-party billing API.
 * It intentionally exhibits flaky behaviour for educational purposes:
 * - sometimes throws an ExternalBillingException (hard failure)
 * - sometimes returns a soft failure response (success=false)
 * - otherwise returns a success with an invoice id
 */
public class ThirdPartyBillingApi {
    private final Random rnd = new Random();

    public static class InvoiceRequest {
        public Long bookingId;
        public BigDecimal amount;
        public String currency;
    }

    public static class InvoiceResponse {
        public boolean success;
        public String invoiceId;
        public String errorMessage;
    }

    public InvoiceResponse createInvoice(InvoiceRequest req) throws ExternalBillingException {
        // simulate variable latency
        try { Thread.sleep(50 + rnd.nextInt(200)); } catch (InterruptedException ignored) {}

        int outcome = rnd.nextInt(10); // 0: hard fail, 1-3: soft fail, 4-9: success

        if (outcome == 0) {
            throw new ExternalBillingException("Simulated network/timeout");
        }

        InvoiceResponse resp = new InvoiceResponse();
        if (outcome <= 3) {
            resp.success = false;
            resp.errorMessage = "Provider declined request (code=" + (100 + outcome) + ")";
            return resp;
        }

        resp.success = true;
        resp.invoiceId = "3P-" + UUID.randomUUID().toString();
        return resp;
    }
}
