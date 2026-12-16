package com.uae.interviewlab.order.exception;

public class ProductUnavailableException extends RuntimeException {
    public ProductUnavailableException(int id) { super("Product " + id + " is currently unavailable"); }
}