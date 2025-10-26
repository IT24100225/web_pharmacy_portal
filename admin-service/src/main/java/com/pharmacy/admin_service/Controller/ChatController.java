package com.pharmacy.admin_service.Controller;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/chat")
public class ChatController {

    @GetMapping
    public String chatPage(HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            return "redirect:/";
        }
        return "chat";
    }

    @PostMapping("/send-message")
    @ResponseBody
    public String sendMessage(@RequestParam String message, HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            return "User not logged in";
        }

        // Simple AI response simulation
        String response = generateAIResponse(message);
        return response;
    }

    private String generateAIResponse(String message) {
        String lowerMessage = message.toLowerCase();
        
        if (lowerMessage.contains("medicine") || lowerMessage.contains("drug")) {
            return "I can help you with information about medicines. Please consult with a pharmacist for specific medical advice.";
        } else if (lowerMessage.contains("prescription")) {
            return "For prescription-related queries, please upload your prescription through the Order Medicine section.";
        } else if (lowerMessage.contains("delivery") || lowerMessage.contains("shipping")) {
            return "You can track your delivery status in the Current Orders section.";
        } else if (lowerMessage.contains("side effect") || lowerMessage.contains("allergy")) {
            return "If you're experiencing side effects or have allergies, please contact your doctor immediately.";
        } else {
            return "Thank you for your message. How can I assist you with your pharmacy needs today?";
        }
    }
}

