package com.unboggling.mudball;

import com.unboggling.model.Booking;

/**
 * BillingClient now looks like a thin wrapper around a third-party billing API.
 * The actual "third-party" is implemented by ThirdPartyBillingApi (internal simulation)
 * and intentionally exhibits flaky behavior to make booking brittle for educational purposes.
 */
public class BillingClient {
    private final ThirdPartyBillingApi api;

    public BillingClient() {
        // In a real app this would be injected or constructed with HTTP config.
        this.api = new ThirdPartyBillingApi();
    }

    public String createInvoice(Booking booking) {
        // Build a simple request object that the third-party API expects
        ThirdPartyBillingApi.InvoiceRequest req = new ThirdPartyBillingApi.InvoiceRequest();
        req.bookingId = booking.getId();
        req.amount = booking.getPrice();
        req.currency = booking.getCurrency();

        try {
            ThirdPartyBillingApi.InvoiceResponse resp = api.createInvoice(req);
            if (!resp.success) {
                // Soft failure from the provider
                throw new RuntimeException("Billing API returned failure: " + resp.errorMessage);
            }
            System.out.println("[BillingClient] Created external invoice " + resp.invoiceId + " for booking " + booking.getId());
            return resp.invoiceId;
        } catch (ExternalBillingException e) {
            // Hard failure (e.g. network timeout). Bubble up as runtime to make the booking brittle.
            System.out.println("[BillingClient] External billing exception: " + e.getMessage());
            throw new RuntimeException("External billing error", e);
        }
    }
}
