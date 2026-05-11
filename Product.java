package com.ws101.galit.ecommerceapi.model;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Represents a product in the e-commerce catalog.
 *
 * <p>This entity holds all relevant information about a product,
 * including pricing, inventory, and categorization data.</p>
 *
 * @author Your Name
 * @see com.ws101.ecommerceapi.service.ProductService
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Product {

    /** Unique identifier for the product. */
    private Long id;

    /** Name of the product. */
    private String name;

    /** Detailed description of the product. */
    private String description;

    /** Price of the product. */
    private Double price;

    /** Category the product belongs to. */
    private String category;

    /** Quantity available in stock. */
    private Integer stockQuantity;

    /** Optional URL pointing to the product image. */
    private String imageUrl;
}