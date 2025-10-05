package ecommerce.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ecommerce.DTO.CartResponseDTO;
import ecommerce.DTO.CartRequestDTO;
import ecommerce.DTO.CartItemRequestDTO;
import ecommerce.entities.CartProduct;
import ecommerce.entities.Product;
import ecommerce.entities.User;
import ecommerce.repository.CartRepository;
import ecommerce.repository.ProductRepository;
import ecommerce.repository.UserRepository;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class CartService {

    private static final Logger logger = LoggerFactory.getLogger(CartService.class);
    public static final String PRODUCT_CACHE = "cart_products";

    @Autowired
    private CartRepository cartRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ProductRepository productRepository;

    @Transactional
    @CachePut(value = PRODUCT_CACHE, key = "#user.getId()")
    public List<CartResponseDTO> addToCart(CartRequestDTO request, User user) {
        List<CartResponseDTO> addedItems = new ArrayList<>();
        
        for (CartItemRequestDTO item : request.items()) {
            Product product = productRepository.findById(item.productId())
                .orElseThrow(() -> new RuntimeException("Product not found with id: " + item.productId()));

            if (product.getQuantity() < item.quantity()) {
                throw new RuntimeException("Insufficient stock for product: " + product.getName());
            }

            CartProduct cartProduct = new CartProduct();
            cartProduct.setName(product.getName());
            cartProduct.setPrice(product.getPrice());
            cartProduct.setQuantity(item.quantity());
            cartProduct.setUser(user);
            cartProduct.setProduct(product); 

            product.setQuantity(product.getQuantity() - item.quantity());
            productRepository.save(product);

            CartProduct savedProduct = cartRepository.save(cartProduct);
            addedItems.add(CartResponseDTO.fromEntity(savedProduct));
        }
        
        return addedItems;
    }

    public List<CartProduct> listUserCartProducts(User user) {
        return cartRepository.findByUser(user);
    }

    @Cacheable(value = PRODUCT_CACHE, key = "#user.getId()")
    public List<CartResponseDTO> listUserProducts(User user) {
        logger.debug("Cache miss - loading products from database for user: {}", user.getId());
        return listUserCartProducts(user).stream()
                .map(CartResponseDTO::fromEntity)
                .collect(Collectors.toList());
    }

    public Optional<CartProduct> getCartItem(Long cartItemId, User user) {
        return cartRepository.findByIdAndUser(cartItemId, user);
    }

    @Transactional
    @CacheEvict(value = PRODUCT_CACHE, key = "#user.getId()")
    public void removeFromCart(Long productId, User user) {
        cartRepository.deleteByIdAndUser(productId, user);
    }

    @Transactional
    @CacheEvict(value = PRODUCT_CACHE, key = "#userId")
    public void clearCart(String userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        cartRepository.deleteAllByUser(user);
    }
}
