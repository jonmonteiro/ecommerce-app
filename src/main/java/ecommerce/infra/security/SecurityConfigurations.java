package ecommerce.infra.security;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
public class SecurityConfigurations {

    private static final String POST_PRODUCT = "/api/product/createProduct";
    private static final String DELETE_PRODUCT = "/api/product/deleteProduct/{id}";
    private static final String PUT_PRODUCT = "/api/product/updateProduct/{id}";
    private static final String GET_PRODUCTS = "/api/product/ListAllProducts";
    private static final String GET_PRODUCT = "/api/product/getProduct/{id}";
    private static final String AUTH_LOGIN_PATH = "/api/auth/login";
    private static final String AUTH_REGISTER_PATH = "/api/auth/register";
    private static final String POST_CART = "/api/cart/addToCart";
    private static final String GET_USER_PRODUCTS = "/api/cart/listUserProducts";
    private static final String DELETE_FROM_CART = "/api/cart/removeFromCart/{productId}";
    private static final String POST_PIX = "/api/payment/pix";
    private static final String GET_PIX = "/api/payment/getPayment/{id}";
    private static final String PATCH_PIX = "/api/payment/cancel/{id}";
    private static final String STRIPE_PAYMENT = "/api/card/checkout";
    private static final String ORDERS = "/api/order/getOrders";
    private static final String ROLE = "ADMIN";

    @Autowired
    SecurityFilter securityFilter;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity httpSecurity) throws Exception {
        return httpSecurity
                .csrf(csrf -> csrf.disable())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(authorize -> authorize
                        .requestMatchers(HttpMethod.POST, AUTH_LOGIN_PATH).permitAll()
                        .requestMatchers(HttpMethod.POST, AUTH_REGISTER_PATH).permitAll()
                        .requestMatchers(HttpMethod.POST, POST_PRODUCT).hasRole(ROLE)
                        .requestMatchers(HttpMethod.DELETE, DELETE_PRODUCT).hasRole(ROLE)
                        .requestMatchers(HttpMethod.PUT, PUT_PRODUCT).hasRole(ROLE)
                        .requestMatchers(HttpMethod.GET, GET_PRODUCTS).hasRole(ROLE)
                        .requestMatchers(HttpMethod.GET, GET_PRODUCT).hasRole(ROLE)
                        .requestMatchers(HttpMethod.POST, POST_CART).hasRole(ROLE)
                        .requestMatchers(HttpMethod.GET, GET_USER_PRODUCTS).hasRole(ROLE)
                        .requestMatchers(HttpMethod.DELETE, DELETE_FROM_CART).hasRole(ROLE)
                        .requestMatchers(HttpMethod.POST, POST_PIX).hasRole(ROLE)
                        .requestMatchers(HttpMethod.POST, STRIPE_PAYMENT).hasRole(ROLE)
                        .requestMatchers(HttpMethod.GET, GET_PIX).hasRole(ROLE)
                        .requestMatchers(HttpMethod.PATCH, PATCH_PIX).hasRole(ROLE)
                        .requestMatchers(HttpMethod.GET, ORDERS).hasRole(ROLE)
                        .anyRequest().authenticated()
                )
                .addFilterBefore(securityFilter, UsernamePasswordAuthenticationFilter.class)
                .build();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authenticationConfiguration) throws Exception {
        return authenticationConfiguration.getAuthenticationManager();
    }

    @Bean
    public PasswordEncoder passwordEncoder(){
        return new BCryptPasswordEncoder();
    }
}
