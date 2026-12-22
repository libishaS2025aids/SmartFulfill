package libi.example.Autonomous.robotic.warehouse.controller;

import jakarta.validation.Valid;
import libi.example.Autonomous.robotic.warehouse.dto.ApiResponse;
import libi.example.Autonomous.robotic.warehouse.entity.Product;
import libi.example.Autonomous.robotic.warehouse.service.ProductService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/products")
@CrossOrigin(origins = "*")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping
    public ApiResponse<List<Product>> getAllProducts(@RequestParam(required = false) String search,
                                                     @RequestParam(required = false) String type) {
        if (search != null && !search.trim().isEmpty()) {
            return ApiResponse.ok("Products found", productService.searchProducts(search));
        }
        if (type != null && !type.trim().isEmpty()) {
            return ApiResponse.ok("Products found by type", productService.getProductsByType(type));
        }
        return ApiResponse.ok("Products retrieved successfully", productService.getAllProducts());
    }

    @GetMapping("/{id}")
    public ApiResponse<Product> getProductById(@PathVariable Long id) {
        return ApiResponse.ok("Product retrieved successfully", productService.getProductById(id));
    }

    @GetMapping("/low-stock")
    public ApiResponse<List<Product>> getLowStockProducts() {
        return ApiResponse.ok("Low stock products retrieved successfully", productService.getLowStockProducts());
    }

    @PostMapping
    public ApiResponse<Product> createProduct(@Valid @RequestBody Product product) {
        Product created = productService.createProduct(product);
        return ApiResponse.ok("Product created successfully", created);
    }

    @PutMapping("/{id}")
    public ApiResponse<Product> updateProduct(@PathVariable Long id, @RequestBody Product product) {
        Product updated = productService.updateProduct(id, product);
        return ApiResponse.ok("Product updated successfully", updated);
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> deleteProduct(@PathVariable Long id) {
        productService.deleteProduct(id);
        return ApiResponse.ok("Product deleted successfully");
    }
}
