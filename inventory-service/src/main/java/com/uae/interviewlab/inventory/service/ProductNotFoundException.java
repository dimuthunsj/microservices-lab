package com.uae.interviewlab.inventory.service;

public class ProductNotFoundException extends RuntimeException {
    public ProductNotFoundException(int productId) {
        super("Product " + productId + " was not found in inventory.");
    }
}