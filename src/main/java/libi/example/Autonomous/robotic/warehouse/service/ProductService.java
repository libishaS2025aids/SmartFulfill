package libi.example.Autonomous.robotic.warehouse.service;

import libi.example.Autonomous.robotic.warehouse.entity.Product;
import libi.example.Autonomous.robotic.warehouse.exception.DuplicateResourceException;
import libi.example.Autonomous.robotic.warehouse.exception.ResourceNotFoundException;
import libi.example.Autonomous.robotic.warehouse.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import jakarta.persistence.EntityManager;

import java.util.List;

@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final AuditService auditService;
    private final EntityManager entityManager;

    public ProductService(ProductRepository productRepository, AuditService auditService, EntityManager entityManager) {
        this.productRepository = productRepository;
        this.auditService = auditService;
        this.entityManager = entityManager;
    }

    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    public Product getProductById(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with ID: " + id));
    }

    public List<Product> getProductsByType(String type) {
        return productRepository.findByProductType(type.toUpperCase());
    }

    public List<Product> getLowStockProducts() {
        return productRepository.findLowStockProducts();
    }

    @Transactional
    public Product createProduct(Product product) {
        if (productRepository.existsByProductCode(product.getProductCode())) {
            throw new DuplicateResourceException("Product code already exists: " + product.getProductCode());
        }
        if ("SERVICE".equalsIgnoreCase(product.getProductType())) {
            product.setStockQuantity(0);
            product.setReorderLevel(0);
        }
        Product saved = productRepository.save(product);
        auditService.logAction(null, "system", "CREATE", "PRODUCT", saved.getProductId(),
                "Created product: " + saved.getProductCode() + " - " + saved.getProductName());
        return saved;
    }

    @Transactional
    public Product updateProduct(Long id, Product updated) {
        Product existing = getProductById(id);
        if (!existing.getProductCode().equalsIgnoreCase(updated.getProductCode()) &&
            productRepository.existsByProductCode(updated.getProductCode())) {
            throw new DuplicateResourceException("Product code already exists: " + updated.getProductCode());
        }
        existing.setProductCode(updated.getProductCode());
        existing.setProductName(updated.getProductName());
        existing.setProductType(updated.getProductType());
        existing.setCategory(updated.getCategory());
        existing.setDescription(updated.getDescription());
        existing.setUnitPrice(updated.getUnitPrice());
        if ("GOODS".equalsIgnoreCase(updated.getProductType())) {
            existing.setStockQuantity(updated.getStockQuantity());
            existing.setReorderLevel(updated.getReorderLevel());
        } else {
            existing.setStockQuantity(0);
            existing.setReorderLevel(0);
        }
        if (updated.getStatus() != null) {
            existing.setStatus(updated.getStatus());
        }
        auditService.logAction(null, "system", "UPDATE", "PRODUCT", id,
                "Updated product: " + existing.getProductCode());
        return productRepository.save(existing);
    }

    @Transactional
    public void deleteProduct(Long id) {
        Product existing = getProductById(id);
        
        // Manually cascade delete to prevent foreign key constraint violations
        entityManager.createQuery("DELETE FROM Inventory i WHERE i.product = :product")
                .setParameter("product", existing).executeUpdate();
        entityManager.createQuery("DELETE FROM PickOrderItem p WHERE p.product = :product")
                .setParameter("product", existing).executeUpdate();
        entityManager.createQuery("DELETE FROM PurchaseOrderItem p WHERE p.product = :product")
                .setParameter("product", existing).executeUpdate();
        entityManager.createQuery("DELETE FROM CustomerInvoiceItem c WHERE c.product = :product")
                .setParameter("product", existing).executeUpdate();
                
        productRepository.delete(existing);
        auditService.logAction(null, "system", "DELETE", "PRODUCT", id,
                "Deleted product: " + existing.getProductCode());
    }

    public List<Product> searchProducts(String query) {
        if (query == null || query.trim().isEmpty()) {
            return getAllProducts();
        }
        return productRepository.search(query.trim());
    }
}

