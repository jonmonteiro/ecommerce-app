package ecommerce.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import ecommerce.DTO.ProductDTO;
import ecommerce.entities.Product;
import ecommerce.repository.ProductRepository;

@Service
public class ProductService {

    @Autowired
    private ProductRepository productRepository;

    public Product createProduct(ProductDTO productDTO) {
        Product savedProduct = productRepository.save(new Product(productDTO));
        
        return savedProduct;
    }

    public void deleteProduct(Long id) throws JsonProcessingException {        
        productRepository.deleteById(id);
    }

    public Product updateProduct(Long id, ProductDTO productDTO) throws JsonProcessingException {
        return productRepository.findById(id)
            .map(product -> {
                product.setName(productDTO.name());
                product.setPrice(productDTO.price());
                product.setQuantity(productDTO.quantity());
                return productRepository.save(product);
            })
            .orElseThrow(() -> new RuntimeException("Product not found with ID: " + id));
    }

    public Page<Product> getAllProducts(int page, int itens) {
        return productRepository.findAll(PageRequest.of(page, itens));
    }

    public Product getProduct(Long id) {
        return productRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Product not found with ID: " + id));
    }
}
