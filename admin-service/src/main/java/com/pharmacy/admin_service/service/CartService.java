package com.pharmacy.admin_service.service;

import com.pharmacy.admin_service.entity.CartItem;
import com.pharmacy.admin_service.entity.Medicine;
import com.pharmacy.admin_service.entity.User;
import com.pharmacy.admin_service.Repository.CartItemRepository;
import com.pharmacy.admin_service.Repository.MedicineRepository;
import com.pharmacy.admin_service.Repository.UserRepository;
import com.pharmacy.admin_service.dto.CartItemDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class CartService {

    @Autowired
    private CartItemRepository cartItemRepository;

    @Autowired
    private MedicineRepository medicineRepository;

    @Autowired
    private UserRepository userRepository;

    public CartItem addToCart(Long userId, String medicineId, Integer quantity) {
        // Validate user exists
        Optional<User> user = userRepository.findById(userId);
        if (!user.isPresent()) {
            throw new RuntimeException("User not found");
        }

        // Validate medicine exists and has sufficient stock
        Optional<Medicine> medicine = medicineRepository.findById(medicineId);
        if (!medicine.isPresent()) {
            throw new RuntimeException("Medicine not found");
        }

        Medicine med = medicine.get();
        if (med.getQuantity() < quantity) {
            throw new RuntimeException("Insufficient stock. Available: " + med.getQuantity());
        }

        // Check if item already exists in cart
        Optional<CartItem> existingItem = cartItemRepository.findByUserAndMedicine(user.get(), med);
        if (existingItem.isPresent()) {
            CartItem item = existingItem.get();
            int newQuantity = item.getQuantity() + quantity;
            if (med.getQuantity() < newQuantity) {
                throw new RuntimeException("Insufficient stock. Available: " + med.getQuantity());
            }
            item.setQuantity(newQuantity);
            item.setUpdatedAt(LocalDateTime.now());
            return cartItemRepository.save(item);
        } else {
            // Create new cart item
            CartItem cartItem = new CartItem();
            cartItem.setUser(user.get());
            cartItem.setMedicine(med);
            cartItem.setQuantity(quantity);
            cartItem.setPrice(med.getPrice());
            cartItem.setCreatedAt(LocalDateTime.now());
            cartItem.setUpdatedAt(LocalDateTime.now());
            return cartItemRepository.save(cartItem);
        }
    }

    public List<CartItem> getCartItemsByUserId(Long userId) {
        Optional<User> user = userRepository.findById(userId);
        if (!user.isPresent()) {
            throw new RuntimeException("User not found");
        }
        return cartItemRepository.findByUserOrderByCreatedAtDesc(user.get());
    }

    public CartItem updateCartItemQuantity(Long cartItemId, Integer quantity, Long userId) {
        Optional<CartItem> cartItemOpt = cartItemRepository.findById(cartItemId);
        if (!cartItemOpt.isPresent()) {
            throw new RuntimeException("Cart item not found");
        }

        CartItem cartItem = cartItemOpt.get();
        if (!cartItem.getUser().getId().equals(userId)) {
            throw new RuntimeException("Unauthorized access to cart item");
        }

        // Validate medicine stock
        Medicine medicine = cartItem.getMedicine();
        if (medicine.getQuantity() < quantity) {
            throw new RuntimeException("Insufficient stock. Available: " + medicine.getQuantity());
        }

        cartItem.setQuantity(quantity);
        cartItem.setUpdatedAt(LocalDateTime.now());
        return cartItemRepository.save(cartItem);
    }

    public boolean removeFromCart(Long cartItemId, Long userId) {
        Optional<CartItem> cartItemOpt = cartItemRepository.findById(cartItemId);
        if (!cartItemOpt.isPresent()) {
            return false;
        }

        CartItem cartItem = cartItemOpt.get();
        if (!cartItem.getUser().getId().equals(userId)) {
            throw new RuntimeException("Unauthorized access to cart item");
        }

        cartItemRepository.delete(cartItem);
        return true;
    }

    public int getCartItemCount(Long userId) {
        Optional<User> user = userRepository.findById(userId);
        if (!user.isPresent()) {
            return 0;
        }
        return cartItemRepository.countByUser(user.get());
    }

    public void clearCart(Long userId) {
        Optional<User> user = userRepository.findById(userId);
        if (user.isPresent()) {
            cartItemRepository.deleteByUser(user.get());
        }
    }

    public List<CartItemDTO> getCartItems(Long userId) {
        List<CartItem> cartItems = getCartItemsByUserId(userId);
        return cartItems.stream()
                .map(item -> new CartItemDTO(
                        item.getId(),
                        item.getMedicine().getMedicineID(),
                        item.getMedicine().getName(),
                        item.getMedicine().getBrand(),
                        item.getQuantity(),
                        item.getPrice(),
                        item.getPrice() * item.getQuantity()
                ))
                .toList();
    }
}