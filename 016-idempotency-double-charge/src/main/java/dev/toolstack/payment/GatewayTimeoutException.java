package dev.toolstack.payment;

/** What the client sees when the bank's reply never arrives. */
public class GatewayTimeoutException extends RuntimeException {
    public GatewayTimeoutException() {
        super("Read timed out");
    }
}
