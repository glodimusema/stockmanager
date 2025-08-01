package com.example.stockmanager.controller;

import com.example.stockmanager.model.Product;
import com.example.stockmanager.model.Category;
import com.example.stockmanager.repository.ProductRepository;
import com.example.stockmanager.repository.CategoryRepository;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductRepository productRepo;
    private final CategoryRepository categoryRepo;

    public ProductController(ProductRepository productRepo, CategoryRepository categoryRepo) {
        this.productRepo = productRepo;
        this.categoryRepo = categoryRepo;
    }

    // ✅ Liste de tous les produits
    @GetMapping
    public List<Product> getAllProducts() {
        return productRepo.findAll();
    }

    // ✅ Créer un nouveau produit avec sa catégorie
    @PostMapping
    public ResponseEntity<?> createProduct(@RequestBody Product product) {
        if (product.getCategory() == null || product.getCategory().getId() == null) {
            return ResponseEntity.badRequest().body("Catégorie invalide.");
        }

        Optional<Category> categoryOpt = categoryRepo.findById(product.getCategory().getId());
        if (!categoryOpt.isPresent()) {
            return ResponseEntity.badRequest().body("Catégorie non trouvée.");
        }

        // Remplacer l’objet catégorie dans le produit par celui chargé depuis la base
        product.setCategory(categoryOpt.get());
        Product savedProduct = productRepo.save(product);
        return ResponseEntity.ok(savedProduct);
    }

    // ✅ Détails d’un produit
    @GetMapping("/{id}")
    public ResponseEntity<?> getProductById(@PathVariable Long id) {
        Optional<Product> product = productRepo.findById(id);
        return product.map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    // ✅ Mise à jour d’un produit
    @PutMapping("/{id}")
    public ResponseEntity<?> updateProduct(@PathVariable Long id, @RequestBody Product updatedProduct) {
        return productRepo.findById(id).map(product -> {
            product.setName(updatedProduct.getName());
            product.setPrice(updatedProduct.getPrice());
            product.setQuantity(updatedProduct.getQuantity());

            if (updatedProduct.getCategory() != null && updatedProduct.getCategory().getId() != null) {
                categoryRepo.findById(updatedProduct.getCategory().getId())
                        .ifPresent(product::setCategory);
            }

            return ResponseEntity.ok(productRepo.save(product));
        }).orElseGet(() -> ResponseEntity.notFound().build());
    }

    // ✅ Suppression d’un produit
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteProduct(@PathVariable Long id) {
        if (!productRepo.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        productRepo.deleteById(id);
        return ResponseEntity.ok("Produit supprimé avec succès.");
    }
}
