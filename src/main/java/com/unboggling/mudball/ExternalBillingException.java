package com.unboggling.mudball;

/**
 * Represents hard failures from the external billing provider (network/timeouts/etc.)
 */
public class ExternalBillingException extends Exception {
    public ExternalBillingException(String message) {
        super(message);
    }

    public ExternalBillingException(String message, Throwable cause) {
        super(message, cause);
    }
}

