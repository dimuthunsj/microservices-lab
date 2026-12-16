package com.uae.interviewlab.order.exception;

public class ProductNotFoundException extends RuntimeException {
    public ProductNotFoundException(int id) { super("Product " + id + " was not found in inventory"); }
}