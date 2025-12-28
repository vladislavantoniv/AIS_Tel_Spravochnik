package com.phonebook;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.util.List;
import java.util.Optional;

@Controller
public class MessageController {

    @Autowired
    private MessageRepository messageRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private UserService userService;

    @GetMapping("/messages/inbox")
    public String inbox(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        String username = userDetails.getUsername();
        User user = userService.getUserByUsername(username);

        List<Message> receivedMessages = messageRepository.findByReceiverOrderByTimestampDesc(user);
        long unreadCount = messageRepository.countUnreadMessages(user.getId());

        model.addAttribute("messages", receivedMessages);
        model.addAttribute("unreadCount", unreadCount);
        model.addAttribute("currentUser", username);
        return "inbox";
    }

    @GetMapping("/messages/outbox")
    public String outbox(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        String username = userDetails.getUsername();
        User user = userService.getUserByUsername(username);

        List<Message> sentMessages = messageRepository.findBySenderOrderByTimestampDesc(user);

        model.addAttribute("messages", sentMessages);
        model.addAttribute("currentUser", username);
        return "outbox";
    }

    @GetMapping("/messages/send")
    public String sendMessageForm(@RequestParam(required = false) String phone,
                                  @AuthenticationPrincipal UserDetails userDetails,
                                  Model model) {
        String username = userDetails.getUsername();
        User currentUser = userService.getUserByUsername(username);

        model.addAttribute("currentUser", username);
        model.addAttribute("senderPhone", currentUser.getPhone());
        model.addAttribute("receiverPhone", phone != null ? phone : "");
        return "send-message";
    }

    @PostMapping("/messages/send")
    public String sendMessage(@RequestParam String receiverPhone,
                              @RequestParam String content,
                              @AuthenticationPrincipal UserDetails userDetails,
                              RedirectAttributes redirectAttributes) {
        String username = userDetails.getUsername();
        User sender = userService.getUserByUsername(username);

        Optional<User> receiverOptional = userRepository.findByPhone(receiverPhone);

        if (receiverOptional.isEmpty()) {
            redirectAttributes.addFlashAttribute("error",
                    "Пользователь с номером телефона " + receiverPhone + " не найден");
            return "redirect:/messages/send?phone=" + receiverPhone;
        }

        User receiver = receiverOptional.get();

        if (sender.getId().equals(receiver.getId())) {
            redirectAttributes.addFlashAttribute("error",
                    "Нельзя отправлять сообщение самому себе");
            return "redirect:/messages/send?phone=" + receiverPhone;
        }

        Message message = new Message(content, sender, receiver);
        messageRepository.save(message);

        redirectAttributes.addFlashAttribute("success",
                "Сообщение успешно отправлено пользователю " + receiver.getFullName());
        return "redirect:/messages/outbox";
    }

    @GetMapping("/messages/view/{id}")
    public String viewMessage(@PathVariable Long id,
                              @AuthenticationPrincipal UserDetails userDetails,
                              Model model) {
        String username = userDetails.getUsername();
        User currentUser = userService.getUserByUsername(username);

        Message message = messageRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Сообщение не найдено"));

        if (!message.getSender().getId().equals(currentUser.getId()) &&
                !message.getReceiver().getId().equals(currentUser.getId())) {
            return "redirect:/messages/inbox";
        }

        if (message.getReceiver().getId().equals(currentUser.getId()) && !message.isRead()) {
            message.setRead(true);
            messageRepository.save(message);
        }

        model.addAttribute("message", message);
        model.addAttribute("currentUser", username);
        model.addAttribute("isSender", message.getSender().getId().equals(currentUser.getId()));
        return "view-message";
    }

    @GetMapping("/messages/delete/{id}")
    public String deleteMessage(@PathVariable Long id,
                                @AuthenticationPrincipal UserDetails userDetails,
                                RedirectAttributes redirectAttributes) {
        String username = userDetails.getUsername();
        User currentUser = userService.getUserByUsername(username);

        Message message = messageRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Сообщение не найдено"));

        if (!message.getSender().getId().equals(currentUser.getId()) &&
                !message.getReceiver().getId().equals(currentUser.getId())) {
            redirectAttributes.addFlashAttribute("error", "Нет прав для удаления этого сообщения");
            return "redirect:/messages/inbox";
        }

        messageRepository.delete(message);
        redirectAttributes.addFlashAttribute("success", "Сообщение удалено");
        return "redirect:/messages/inbox";
    }

    @GetMapping("/messages/conversation/{userId}")
    public String conversation(@PathVariable Long userId,
                               @AuthenticationPrincipal UserDetails userDetails,
                               Model model) {
        String username = userDetails.getUsername();
        User currentUser = userService.getUserByUsername(username);
        User otherUser = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Пользователь не найден"));

        List<Message> conversation = messageRepository.findConversation(currentUser.getId(), otherUser.getId());

        for (Message message : conversation) {
            if (message.getReceiver().getId().equals(currentUser.getId()) && !message.isRead()) {
                message.setRead(true);
                messageRepository.save(message);
            }
        }

        model.addAttribute("conversation", conversation);
        model.addAttribute("currentUser", currentUser);
        model.addAttribute("otherUser", otherUser);
        model.addAttribute("currentUsername", username);
        return "conversation";
    }
}