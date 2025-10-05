package ecommerce.service;

import ecommerce.DTO.CartRequestDTO;
import ecommerce.DTO.CartResponseDTO;
import ecommerce.DTO.CartItemRequestDTO;
import ecommerce.entities.CartProduct;
import ecommerce.entities.Product;
import ecommerce.entities.User;
import ecommerce.entities.UserRole;
import ecommerce.repository.CartRepository;
import ecommerce.repository.ProductRepository;
import ecommerce.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class CartServiceTest {

    @Mock
    private CartRepository cartRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private CartService cartService;

    private User testUser;
    private Product testProduct;
    private CartProduct testCartProduct;
    private CartRequestDTO testCartRequest;

    @BeforeEach
    void setUp() {
        // Create test user
        testUser = new User("testlogin", "password123", UserRole.USER);
        // Use reflection to set the ID since it's a final field
        try {
            var field = User.class.getDeclaredField("id");
            field.setAccessible(true);
            field.set(testUser, UUID.randomUUID().toString());
        } catch (Exception e) {
            e.printStackTrace();
        }

        // Create test product
        testProduct = new Product();
        testProduct.setId(1L);
        testProduct.setName("Test Product");
        testProduct.setPrice(100.0);
        testProduct.setQuantity(10);

        // Create test cart product
        testCartProduct = new CartProduct();
        testCartProduct.setId(1L);
        testCartProduct.setName(testProduct.getName());
        testCartProduct.setPrice(testProduct.getPrice());
        testCartProduct.setQuantity(2);
        testCartProduct.setUser(testUser);
        testCartProduct.setProduct(testProduct);

        // Create test cart request
        testCartRequest = new CartRequestDTO(List.of(
            new CartItemRequestDTO(testProduct.getId(), 2)
        ));
    }

    @Test
    void testAddToCart_Success() {
        // Arrange
        when(productRepository.findById(testProduct.getId())).thenReturn(Optional.of(testProduct));
        when(cartRepository.save(any(CartProduct.class))).thenReturn(testCartProduct);

        // Act
        List<CartResponseDTO> result = cartService.addToCart(testCartRequest, testUser);

        // Assert
        assertFalse(result.isEmpty());
        assertEquals(1, result.size());
        assertEquals(testProduct.getName(), result.get(0).productName());
        assertEquals(testProduct.getPrice(), result.get(0).price());
        assertEquals(2, result.get(0).quantity());
        verify(productRepository).save(any(Product.class));
        verify(cartRepository).save(any(CartProduct.class));
    }

    @Test
    void testAddToCart_InsufficientStock() {
        // Arrange
        testCartRequest = new CartRequestDTO(List.of(
            new CartItemRequestDTO(testProduct.getId(), 20) // Quantity greater than available
        ));
        when(productRepository.findById(testProduct.getId())).thenReturn(Optional.of(testProduct));

        // Act & Assert
        assertThrows(RuntimeException.class, () -> cartService.addToCart(testCartRequest, testUser));
        verify(cartRepository, never()).save(any());
    }

    @Test
    void testClearCart() {
        // Arrange
        when(userRepository.findById(testUser.getId())).thenReturn(Optional.of(testUser));

        // Act
        cartService.clearCart(testUser.getId());

        // Assert
        verify(cartRepository).deleteAllByUser(testUser);
    }

    @Test
    void testGetCartItem_Found() {
        // Arrange
        when(cartRepository.findByIdAndUser(testCartProduct.getId(), testUser))
            .thenReturn(Optional.of(testCartProduct));

        // Act
        Optional<CartProduct> result = cartService.getCartItem(testCartProduct.getId(), testUser);

        // Assert
        assertTrue(result.isPresent());
        assertEquals(testCartProduct.getId(), result.get().getId());
        assertEquals(testCartProduct.getName(), result.get().getName());
    }

    @Test
    void testListUserCartProducts() {
        // Arrange
        List<CartProduct> expectedProducts = Arrays.asList(testCartProduct);
        when(cartRepository.findByUser(testUser)).thenReturn(expectedProducts);

        // Act
        List<CartProduct> result = cartService.listUserCartProducts(testUser);

        // Assert
        assertFalse(result.isEmpty());
        assertEquals(1, result.size());
        assertEquals(testCartProduct.getId(), result.get(0).getId());
        assertEquals(testCartProduct.getName(), result.get(0).getName());
    }

    @Test
    void testListUserProducts() {
        // Arrange
        List<CartProduct> cartProducts = Arrays.asList(testCartProduct);
        when(cartRepository.findByUser(testUser)).thenReturn(cartProducts);

        // Act
        List<CartResponseDTO> result = cartService.listUserProducts(testUser);

        // Assert
        assertFalse(result.isEmpty());
        assertEquals(1, result.size());
        assertEquals(testCartProduct.getName(), result.get(0).productName());
        assertEquals(testCartProduct.getPrice(), result.get(0).price());
        assertEquals(testCartProduct.getQuantity(), result.get(0).quantity());
    }

    @Test
    void testRemoveFromCart() {
        // Arrange
        Long productId = 1L;

        // Act
        cartService.removeFromCart(productId, testUser);

        // Assert
        verify(cartRepository).deleteByIdAndUser(productId, testUser);
    }
}
