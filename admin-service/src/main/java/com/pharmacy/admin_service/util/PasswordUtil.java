package com.pharmacy.admin_service.util;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;

public class PasswordUtil {
    
    private static final String ALGORITHM = "SHA-256";
    private static final int SALT_LENGTH = 16;
    
    /**
     * Encrypts a password using SHA-256 with salt
     * @param password the plain text password
     * @return the encrypted password with salt
     */
    public static String encrypt(String password) {
        try {
            // Generate a random salt
            SecureRandom random = new SecureRandom();
            byte[] salt = new byte[SALT_LENGTH];
            random.nextBytes(salt);
            
            // Hash the password with salt
            MessageDigest md = MessageDigest.getInstance(ALGORITHM);
            md.update(salt);
            byte[] hashedPassword = md.digest(password.getBytes());
            
            // Combine salt and hashed password
            byte[] combined = new byte[salt.length + hashedPassword.length];
            System.arraycopy(salt, 0, combined, 0, salt.length);
            System.arraycopy(hashedPassword, 0, combined, salt.length, hashedPassword.length);
            
            return Base64.getEncoder().encodeToString(combined);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Error encrypting password", e);
        }
    }
    
    /**
     * Checks if a plain text password matches the stored encrypted password
     * @param plainPassword the plain text password to check
     * @param storedPassword the stored encrypted password
     * @return true if passwords match, false otherwise
     */
    public static boolean checkPassword(String plainPassword, String storedPassword) {
        try {
            // Decode the stored password
            byte[] combined = Base64.getDecoder().decode(storedPassword);
            
            // Extract salt and hashed password
            byte[] salt = new byte[SALT_LENGTH];
            byte[] hashedPassword = new byte[combined.length - SALT_LENGTH];
            System.arraycopy(combined, 0, salt, 0, SALT_LENGTH);
            System.arraycopy(combined, SALT_LENGTH, hashedPassword, 0, hashedPassword.length);
            
            // Hash the plain password with the extracted salt
            MessageDigest md = MessageDigest.getInstance(ALGORITHM);
            md.update(salt);
            byte[] hashedPlainPassword = md.digest(plainPassword.getBytes());
            
            // Compare the hashed passwords
            return MessageDigest.isEqual(hashedPassword, hashedPlainPassword);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Error checking password", e);
        }
    }
}

