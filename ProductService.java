package com.ws101.galit.ecommerceapi.service;

import com.ws101.galit.ecommerceapi.model.Product;
import com.ws101.galit.ecommerceapi.model.ProductNotFoundException;

import org.springframework.stereotype.Service;
 
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;
 
/**
 * Service class for product-related operations.
 *
 * <p>Provides business logic for filtering, searching, and managing products.
 * This class acts as an intermediary between the API controller and the
 * in-memory data store ({@code List<Product>}).</p>
 *
 * <p><b>Note:</b> All data is stored in-memory and will be reset on application restart.</p>
 *
 * @author Your Name
 * @see Product
 */
@Service
public class ProductService {
 
    /** In-memory list acting as the data store for all products. */
    private final List<Product> productList = new ArrayList<>();
 
    /** Atomic counter used to generate unique product IDs safely. */
    private final AtomicLong idCounter = new AtomicLong(1);
 
    // ----------------------------------------------------------------
    // Constructor — seed sample data
    // ----------------------------------------------------------------
 
    /**
     * Initializes the service and populates the in-memory store
     * with 10 sample products across various categories.
     */
    public ProductService() {
        productList.add(new Product(idCounter.getAndIncrement(), "Wireless Headphones",
                "Over-ear Bluetooth headphones with noise cancellation", 79.99,
                "Electronics", 45, "https://example.com/images/headphones.jpg"));
 
        productList.add(new Product(idCounter.getAndIncrement(), "Running Shoes",
                "Lightweight mesh running shoes for everyday training", 59.99,
                "Footwear", 120, "https://example.com/images/shoes.jpg"));
 
        productList.add(new Product(idCounter.getAndIncrement(), "Stainless Steel Water Bottle",
                "32 oz insulated bottle keeps drinks cold for 24 hours", 24.99,
                "Kitchen", 200, "https://example.com/images/bottle.jpg"));
 
        productList.add(new Product(idCounter.getAndIncrement(), "Yoga Mat",
                "Non-slip 6mm thick exercise mat with carrying strap", 34.99,
                "Sports", 88, "https://example.com/images/yoga-mat.jpg"));
 
        productList.add(new Product(idCounter.getAndIncrement(), "Mechanical Keyboard",
                "Compact TKL keyboard with Cherry MX Blue switches", 109.99,
                "Electronics", 30, "https://example.com/images/keyboard.jpg"));
 
        productList.add(new Product(idCounter.getAndIncrement(), "Ceramic Coffee Mug",
                "12 oz handmade ceramic mug, dishwasher safe", 14.99,
                "Kitchen", 300, "https://example.com/images/mug.jpg"));
 
        productList.add(new Product(idCounter.getAndIncrement(), "Denim Jacket",
                "Classic slim-fit denim jacket, available in multiple washes", 49.99,
                "Clothing", 75, "https://example.com/images/jacket.jpg"));
 
        productList.add(new Product(idCounter.getAndIncrement(), "LED Desk Lamp",
                "Touch-controlled lamp with 5 brightness levels and USB port", 39.99,
                "Electronics", 60, "https://example.com/images/lamp.jpg"));
 
        productList.add(new Product(idCounter.getAndIncrement(), "Backpack 20L",
                "Water-resistant daypack with padded laptop compartment", 44.99,
                "Accessories", 55, "https://example.com/images/backpack.jpg"));
 
        productList.add(new Product(idCounter.getAndIncrement(), "Plant-Based Protein Powder",
                "Vanilla flavored, 25g protein per serving, 30 servings", 29.99,
                "Health", 140, "https://example.com/images/protein.jpg"));
    }
 
    // ----------------------------------------------------------------
    // Read operations
    // ----------------------------------------------------------------
 
    /**
     * Returns all products currently stored in memory.
     *
     * @return a {@code List<Product>} containing every product; never {@code null}
     */
    public List<Product> getAllProducts() {
        return new ArrayList<>(productList);
    }
 
    /**
     * Finds a single product by its unique ID.
     *
     * @param id the ID of the product to retrieve; must not be {@code null}
     * @return the matching {@link Product}
     * @throws ProductNotFoundException if no product with the given ID exists
     */
    public Product getProductById(Long id) {
        return productList.stream()
                .filter(p -> p.getId().equals(id))
                .findFirst()
                .orElseThrow();
    }
 
    // ----------------------------------------------------------------
    // Filter operations
    // ----------------------------------------------------------------
 
    /**
     * Filters products using a named filter type and a string value.
     *
     * <p>Supported {@code filterType} values:</p>
     * <ul>
     *   <li>{@code "category"} — case-insensitive exact match on category</li>
     *   <li>{@code "name"} — case-insensitive substring match on product name</li>
     *   <li>{@code "price"} — products whose price is ≤ the given {@code filterValue}</li>
     * </ul>
     *
     * @param filterType  the dimension to filter by (category, name, or price)
     * @param filterValue the value to match or compare against
     * @return a {@code List<Product>} of matching products; empty list if none match
     * @throws IllegalArgumentException if {@code filterType} is unrecognized or
     *                                  {@code filterValue} is not a valid number for
     *                                  the {@code "price"} filter
     */
    public List<Product> filterProducts(String filterType, String filterValue) {
        return switch (filterType.toLowerCase()) {
            case "category" -> filterByCategory(filterValue);
            case "name"     -> filterByName(filterValue);
            case "price"    -> filterByMaxPrice(filterValue);
            default -> throw new IllegalArgumentException(
                    "Unknown filterType: '" + filterType + "'. Valid values are: category, name, price.");
        };
    }
 
    /**
     * Filters products by category (case-insensitive exact match).
     *
     * @param category the category to filter by; must not be blank
     * @return a {@code List<Product>} whose category matches the given value
     * @see #filterProducts(String, String)
     */
    private List<Product> filterByCategory(String category) {
        return productList.stream()
                .filter(p -> p.getCategory().equalsIgnoreCase(category))
                .collect(Collectors.toList());
    }
 
    /**
     * Filters products whose name contains the given substring (case-insensitive).
     *
     * @param name the substring to search for within product names
     * @return a {@code List<Product>} whose names contain the given substring
     * @see #filterProducts(String, String)
     */
    private List<Product> filterByName(String name) {
        return productList.stream()
                .filter(p -> p.getName().toLowerCase().contains(name.toLowerCase()))
                .collect(Collectors.toList());
    }
 
    /**
     * Filters products by price range.
     *
     * <p>Returns products whose price is less than or equal to the given maximum.</p>
     *
     * @param maxPriceStr the maximum price as a string; will be parsed to {@code double}
     * @return a {@code List<Product>} with price ≤ maxPrice; empty list if none qualify
     * @throws IllegalArgumentException if {@code maxPriceStr} cannot be parsed as a number
     * @see #filterProducts(String, String)
     */
    private List<Product> filterByMaxPrice(String maxPriceStr) {
        double maxPrice;
        try {
            maxPrice = Double.parseDouble(maxPriceStr);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                    "filterValue must be a valid number when filterType is 'price'. Got: " + maxPriceStr);
        }
 
        List<Product> collect = productList.stream()
                .filter((Product p) -> p.getPrice() <= maxPrice)
                .collect(Collectors.toList());
        return collect;
    }
 
    // ----------------------------------------------------------------
    // Create / Update / Delete operations
    // ----------------------------------------------------------------
 
    public List<Product> getProductList() {
        return productList;
    }

    /**
     * Adds a new product to the catalog.
     *
     * <p>The provided product's ID is ignored; a new unique ID is assigned automatically.</p>
     *
     * @param product the product data to persist; must not be {@code null}
     * @return the saved {@link Product} with its generated ID
     */
    public Product createProduct(Product product) {
        product.setId(idCounter.getAndIncrement());
        productList.add(product);
        return product;
    }
 
    /**
     * Replaces an existing product entirely (HTTP PUT semantics).
     *
     * <p>All fields of the stored product are overwritten with those from
     * {@code updated}. The product's ID is preserved.</p>
     *
     * @param id      the ID of the product to replace
     * @param updated the new product data; must not be {@code null}
     * @return the updated {@link Product}
     * @throws ProductNotFoundException if no product with {@code id} exists
     */
    public Product replaceProduct(Long id, Product updated) {
        Product existing = getProductById(id);
        existing.setPrice(updated.getPrice());
        String description = updated.getDescription();
        existing.setDescription(description);
        existing.setName(updated.getName());
        existing.setCategory(updated.getCategory());
        existing.setStockQuantity(updated.getStockQuantity());
        String imageUrl = updated.getImageUrl();
        existing.setImageUrl(imageUrl);
        return existing;
    }
 
    /**
     * Partially updates an existing product (HTTP PATCH semantics).
     *
     * <p>Only non-{@code null} fields in {@code patch} are applied;
     * all other fields retain their current values.</p>
     *
     * @param id    the ID of the product to patch
     * @param patch an object containing only the fields to update
     * @return the patched {@link Product}
     * @throws ProductNotFoundException if no product with {@code id} exists
     */
    public Product patchProduct(Long id, Product patch) {
        Product existing = getProductById(id);
 
        // Apply only non-null fields from the patch object
        if (patch.getName()          != null) existing.setName(patch.getName());
        if (patch.getDescription()   != null) existing.setDescription(patch.getDescription());
        boolean b = patch.getPrice()         != null;
        if (b) existing.setPrice(patch.getPrice());
        if (patch.getCategory()      != null) existing.setCategory(patch.getCategory());
        if (patch.getStockQuantity() != null) existing.setStockQuantity(patch.getStockQuantity());
        if (patch.getImageUrl()      != null) existing.setImageUrl(patch.getImageUrl());
 
        return existing;
    }
 
    /**
     * Removes a product from the catalog by its ID.
     *
     * @param id the ID of the product to delete
     * @throws ProductNotFoundException if no product with {@code id} exists
     */
    public void deleteProduct(Long id) {
        Product product = getProductById(id);
        productList.remove(product);
    }
}