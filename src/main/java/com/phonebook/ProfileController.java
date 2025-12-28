package com.phonebook;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class ProfileController {

    @Autowired
    private UserService userService;

    @Autowired
    private MessageRepository messageRepository;

    @GetMapping("/profile")
    public String profile(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        String username = userDetails.getUsername();
        User user = userService.getUserByUsername(username);

        long unreadCount = messageRepository.countUnreadMessages(user.getId());

        model.addAttribute("user", user);
        model.addAttribute("unreadCount", unreadCount);
        return "profile";
    }

    @GetMapping("/profile/edit")
    public String editProfileForm(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        String username = userDetails.getUsername();
        User user = userService.getUserByUsername(username);

        model.addAttribute("user", user);
        return "edit-profile";
    }

    @PostMapping("/profile/update")
    public String updateProfile(@AuthenticationPrincipal UserDetails userDetails,
                                @RequestParam String email,
                                @RequestParam String lastName,
                                @RequestParam String firstName,
                                @RequestParam(required = false) String middleName,
                                @RequestParam String phone,
                                @RequestParam String status,
                                RedirectAttributes redirectAttributes) {
        String username = userDetails.getUsername();

        try {
            userService.updateUserProfile(username, email, lastName, firstName, middleName, phone, status);
            redirectAttributes.addFlashAttribute("success", "Профиль успешно обновлен!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Ошибка при обновлении профиля: " + e.getMessage());
        }

        return "redirect:/profile";
    }

    @PostMapping("/profile/update-status")
    public String updateStatus(@AuthenticationPrincipal UserDetails userDetails,
                               @RequestParam String status,
                               RedirectAttributes redirectAttributes) {
        String username = userDetails.getUsername();

        try {
            userService.updateUserStatus(username, status);
            redirectAttributes.addFlashAttribute("success", "Статус успешно обновлен!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Ошибка при обновлении статуса: " + e.getMessage());
        }

        return "redirect:/profile";
    }
}