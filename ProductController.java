package com.ws101.galit.ecommerceapi.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ws101.galit.ecommerceapi.model.Product;
import com.ws101.galit.ecommerceapi.service.ProductService;

/**
 * REST controller that exposes the product catalog API.
 *
 * <p>Acts as the bridge between HTTP requests and the {@link ProductService}.
 * Responsibilities are limited to routing, basic input validation, and
 * mapping service results to appropriate HTTP responses.</p>
 *
 * <p>Base path: {@code /api/v1/products}</p>
 *
 * @author Your Name
 * @see ProductService
 */
@RestController
@RequestMapping("/api/v1/products")
public class ProductController {

    private final ProductService productService;

    /**
     * Constructs the controller with its required service dependency.
     *
     * @param productService the service handling product business logic
     */
    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    // ----------------------------------------------------------------
    // GET  /api/v1/products
    // ----------------------------------------------------------------

    /**
     * Retrieves all products in the catalog.
     *
     * @return {@code 200 OK} with the full product list in the body
     */
    @GetMapping
    public ResponseEntity<List<Product>> getAllProducts() {
        return ResponseEntity.ok(productService.getAllProducts());
    }

    // ----------------------------------------------------------------
    // GET  /api/v1/products/{id}
    // ----------------------------------------------------------------

    /**
     * Retrieves a single product by its unique ID.
     *
     * @param id the product ID extracted from the URL path
     * @return {@code 200 OK} with the product, or {@code 404 Not Found}
     *         if the ID does not match any product
     */
    @GetMapping("/{id}")
    public ResponseEntity<Product> getProductById(@PathVariable Long id) {
        return ResponseEntity.ok(productService.getProductById(id));
    }

    // ----------------------------------------------------------------
    // GET  /api/v1/products/filter?filterType=<type>&filterValue=<value>
    // ----------------------------------------------------------------

    /**
     * Filters products by a given dimension and value.
     *
     * <p>Supported {@code filterType} values:</p>
     * <ul>
     *   <li>{@code category} — exact category match (case-insensitive)</li>
     *   <li>{@code name}     — substring match on product name (case-insensitive)</li>
     *   <li>{@code price}    — returns products with price ≤ filterValue</li>
     * </ul>
     *
     * @param filterType  the field to filter by
     * @param filterValue the value to compare against
     * @return {@code 200 OK} with a (possibly empty) list of matching products,
     *         or {@code 400 Bad Request} if {@code filterType} is unrecognized
     */
    @GetMapping("/filter")
    public ResponseEntity<List<Product>> filterProducts(
            @RequestParam String filterType,
            @RequestParam String filterValue) {
        return ResponseEntity.ok(productService.filterProducts(filterType, filterValue));
    }

    // ----------------------------------------------------------------
    // POST  /api/v1/products
    // ----------------------------------------------------------------

    /**
     * Creates a new product and adds it to the catalog.
     *
     * <p>The {@code id} field in the request body is ignored; the server
     * assigns a unique ID automatically.</p>
     *
     * @param product the product to create, deserialized from the JSON request body
     * @return {@code 201 Created} with the saved product (including its generated ID),
     *         or {@code 400 Bad Request} if required fields are missing or invalid
     */
    @PostMapping
    public ResponseEntity<Product> createProduct(@RequestBody Product product) {
        validateProduct(product);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(productService.createProduct(product));
    }

    // ----------------------------------------------------------------
    // PUT  /api/v1/products/{id}
    // ----------------------------------------------------------------

    /**
     * Replaces an existing product entirely.
     *
     * <p>All fields of the stored product are overwritten with the values
     * provided in the request body. Use PATCH for partial updates.</p>
     *
     * @param id      the ID of the product to replace
     * @param product the replacement product data from the JSON request body
     * @return {@code 200 OK} with the updated product,
     *         or {@code 404 Not Found} if the ID does not exist,
     *         or {@code 400 Bad Request} if required fields are invalid
     */
    @PutMapping("/{id}")
    public ResponseEntity<Product> replaceProduct(
            @PathVariable Long id,
            @RequestBody Product product) {
        validateProduct(product);
        return ResponseEntity.ok(productService.replaceProduct(id, product));
    }

    // ----------------------------------------------------------------
    // PATCH  /api/v1/products/{id}
    // ----------------------------------------------------------------

    /**
     * Partially updates an existing product.
     *
     * <p>Only fields present (non-null) in the request body are applied;
     * omitted fields retain their current values.</p>
     *
     * @param id    the ID of the product to patch
     * @param patch an object containing only the fields to update
     * @return {@code 200 OK} with the updated product,
     *         or {@code 404 Not Found} if the ID does not exist
     */
    @PatchMapping("/{id}")
    public ResponseEntity<Product> patchProduct(
            @PathVariable Long id,
            @RequestBody Product patch) {
        return ResponseEntity.ok(productService.patchProduct(id, patch));
    }

    // ----------------------------------------------------------------
    // DELETE  /api/v1/products/{id}
    // ----------------------------------------------------------------

    /**
     * Deletes a product from the catalog.
     *
     * @param id the ID of the product to delete
     * @return {@code 204 No Content} on success,
     *         or {@code 404 Not Found} if the ID does not exist
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(@PathVariable Long id) {
        productService.deleteProduct(id);
        return ResponseEntity.noContent().build();
    }

    // ----------------------------------------------------------------
    // Private helpers
    // ----------------------------------------------------------------

    /**
     * Validates required fields for POST and PUT requests.
     *
     * <p>Checks that name, price, category, and stockQuantity satisfy
     * the minimum requirements before persisting the product.</p>
     *
     * @param product the product to validate
     * @throws IllegalArgumentException if any required field is missing or invalid
     */
    private void validateProduct(Product product) {
        if (product.getName() == null || ((String) product.getName()).isBlank()) {
            throw new IllegalArgumentException("Product name is required and must not be blank.");
        }
        if (((String) product.getName()).trim().length() < 2) {
            throw new IllegalArgumentException("Product name must be at least 2 characters long.");
        }
        if (product.getPrice() != null && ((Number) product.getPrice()).doubleValue() <= 0) {
            throw new IllegalArgumentException("Price is required and must be a positive number.");
        }
        if (product.getCategory() == null || ((String) product.getCategory()).isBlank()) {
            throw new IllegalArgumentException("Category is required and must not be blank.");
        }
        if (product.getStockQuantity() == null || product.getStockQuantity() < 0) {
            throw new IllegalArgumentException("Stock quantity is required and must be zero or greater.");
        }
    }
}