package com.ws101.galit.ecommerceapi.model;

/**
 * Exception thrown when a requested product cannot be found in the catalog.
 *
 * <p>This is a runtime exception caught by the global exception handler,
 * which maps it to an HTTP 404 Not Found response.</p>
 *
 * @author Your Name
 * @see com.ws101.ecommerceapi.controller.GlobalExceptionHandler
 */
public class ProductNotFoundException extends RuntimeException {
 
    /**
     * Constructs a new {@code ProductNotFoundException} with a detail message
     * that includes the missing product's ID.
     *
     * @param id the ID of the product that was not found
     */
    public ProductNotFoundException(Long id) {
        super("Product with ID " + id + " was not found.");
    }
}
 