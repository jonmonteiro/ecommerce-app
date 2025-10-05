package ecommerce.service;

import ecommerce.DTO.ProductDTO;
import ecommerce.entities.Product;
import ecommerce.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import java.util.List;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private ProductService productService;

    private ProductDTO productDTO;
    private Product product;

    @BeforeEach
    void setUp() {
        productDTO = new ProductDTO(null, "Test Product", 100.0, 10);
        product = new Product(productDTO);
        product.setId(1L);
    }

    @Test
    void testCreateProduct() {
        when(productRepository.save(any(Product.class))).thenReturn(product);

        Product savedProduct = productService.createProduct(productDTO);

        assertNotNull(savedProduct);
        assertEquals(product.getName(), savedProduct.getName());
        assertEquals(product.getPrice(), savedProduct.getPrice());
        assertEquals(product.getQuantity(), savedProduct.getQuantity());
        verify(productRepository).save(any(Product.class));
    }

    @Test
    void testDeleteProduct() throws Exception {
        Long productId = 1L;
        doNothing().when(productRepository).deleteById(productId);

        assertDoesNotThrow(() -> productService.deleteProduct(productId));
        verify(productRepository).deleteById(productId);
    }

    @Test
    void testGetAllProducts() {
        int page = 0;
        int size = 10;
        List<Product> products = List.of(product);
        Page<Product> productPage = new PageImpl<>(products);
        
        when(productRepository.findAll(any(PageRequest.class))).thenReturn(productPage);

        Page<Product> result = productService.getAllProducts(page, size);

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertEquals(products.get(0).getName(), result.getContent().get(0).getName());
        verify(productRepository).findAll(any(PageRequest.class));
    }

    @Test
    void testGetProduct() {
        Long productId = 1L;
        when(productRepository.findById(productId)).thenReturn(Optional.of(product));

        Product foundProduct = productService.getProduct(productId);

        assertNotNull(foundProduct);
        assertEquals(product.getName(), foundProduct.getName());
        assertEquals(product.getPrice(), foundProduct.getPrice());
        verify(productRepository).findById(productId);
    }

    @Test
    void testGetProduct_NotFound() {
        Long productId = 1L;
        when(productRepository.findById(productId)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> productService.getProduct(productId));
        verify(productRepository).findById(productId);
    }

    @Test
    void testUpdateProduct() throws Exception {
        Long productId = 1L;
        ProductDTO updateDTO = new ProductDTO(null, "Updated Product", 150.0, 15);
        Product updatedProduct = new Product(updateDTO);
        updatedProduct.setId(productId);

        when(productRepository.findById(productId)).thenReturn(Optional.of(product));
        when(productRepository.save(any(Product.class))).thenReturn(updatedProduct);

        Product result = productService.updateProduct(productId, updateDTO);

        assertNotNull(result);
        assertEquals(updateDTO.name(), result.getName());
        assertEquals(updateDTO.price(), result.getPrice());
        assertEquals(updateDTO.quantity(), result.getQuantity());
        verify(productRepository).findById(productId);
        verify(productRepository).save(any(Product.class));
    }

    @Test
    void testUpdateProduct_NotFound() throws Exception {
        Long productId = 1L;
        when(productRepository.findById(productId)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, 
            () -> productService.updateProduct(productId, productDTO));
        verify(productRepository).findById(productId);
        verify(productRepository, never()).save(any(Product.class));
    }
}
