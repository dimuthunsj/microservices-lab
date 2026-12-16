package com.uae.interviewlab.order.exception;

public class InsufficientInventoryException extends RuntimeException {
    public InsufficientInventoryException(int requested, int available) {
        super("Requested quantity " + requested + " exceeds available quantity " + available);
    }
}