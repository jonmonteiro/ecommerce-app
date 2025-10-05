package ecommerce.repository;

import ecommerce.entities.CartProduct;
import ecommerce.entities.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface CartRepository extends JpaRepository<CartProduct, Long> {
    List<CartProduct> findByUser(User user);
    Optional<CartProduct> findByIdAndUser(Long id, User user);
    void deleteByIdAndUser(Long productId, User user);
    void deleteAllByUser(User user);
}
