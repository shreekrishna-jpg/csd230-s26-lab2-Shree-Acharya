package csd230.s26.lab1.controllers;

import csd230.s26.lab1.entities.*;
import csd230.s26.lab1.repositories.*;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class CartController {
    private final CartRepository cartRepository;
    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;

    public CartController(CartRepository cartRepository, ProductRepository productRepository, OrderRepository orderRepository) {
        this.cartRepository = cartRepository;
        this.productRepository = productRepository;
        this.orderRepository = orderRepository;
    }

    // 1. VIEW CART
    @GetMapping("/cart")
    public String viewCart(Model model) {
        Long defaultCartId = 1L;
        CartEntity cart = cartRepository.findById(defaultCartId)
                .orElseGet(() -> {
                    CartEntity newCart = new CartEntity();
                    newCart.setId(defaultCartId);
                    return cartRepository.save(newCart);
                });
        model.addAttribute("cart", cart);
        return "cartDetails";
    }

    // 2. ADD TO CART
    @GetMapping("/cart/add/{productId}")
    public String addToCart(@PathVariable Long productId) {
        Long defaultCartId = 1L;
        CartEntity cart = cartRepository.findById(defaultCartId).orElse(null);
        ProductEntity product = productRepository.findById(productId).orElse(null);

        if (cart != null && product != null) {
            cart.addProduct(product);
            cartRepository.save(cart);
        }
        return "redirect:/books";
    }

    // 3. REMOVE FROM CART
    @GetMapping("/cart/remove/{productId}")
    public String removeFromCart(@PathVariable Long productId) {
        Long defaultCartId = 1L;
        CartEntity cart = cartRepository.findById(defaultCartId).orElse(null);
        ProductEntity product = productRepository.findById(productId).orElse(null);

        if (cart != null && product != null) {
            cart.getProducts().remove(product);
            cartRepository.save(cart);
        }
        return "redirect:/cart";
    }

    // 4. CHECKOUT
    @Transactional
    @PostMapping("/cart/checkout")
    public String checkout(Model model) {
        Long defaultCartId = 1L;
        CartEntity cart = cartRepository.findById(defaultCartId).orElse(null);

        if (cart == null || cart.getProducts().isEmpty()) {
            return "redirect:/cart";
        }

        OrderEntity order = new OrderEntity();
        double total = 0.0;

        for (ProductEntity product : cart.getProducts()) {
            // Add price to total
            total += product.getPrice();

            // Decrement copies if it's a Publication (Book or Magazine)
            if (product instanceof PublicationEntity publication) {
                int current = publication.getCopies();
                if (current > 0) {
                    publication.setCopies(current - 1);
                    productRepository.save(publication);
                }
            }

            order.getProducts().add(product);
        }

        order.setTotalAmount(total);
        orderRepository.save(order);

        // Clear the cart
        cart.getProducts().clear();
        cartRepository.save(cart);

        model.addAttribute("order", order);
        return "orderDetails";
    }
}