package com.uae.interviewlab.order.exception;

public class InventoryServiceUnavailableException extends RuntimeException {
    public InventoryServiceUnavailableException() { super("Inventory service could not be reached or returned an error"); }
    public InventoryServiceUnavailableException(Throwable cause) {
        super("Inventory service could not be reached or returned an error", cause);
    }
}