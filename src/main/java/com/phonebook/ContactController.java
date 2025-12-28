package com.phonebook;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@Controller
public class ContactController {

    @Autowired
    private ContactRepository contactRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PhoneNumberRepository phoneNumberRepository;

    @Autowired
    private MessageRepository messageRepository; // Добавляем репозиторий сообщений

    @GetMapping("/")
    public String index(@RequestParam(required = false) String search,
                        @RequestParam(required = false) String sortBy,
                        @RequestParam(required = false) String sortOrder,
                        @AuthenticationPrincipal UserDetails userDetails,
                        Model model) {
        String username = userDetails.getUsername();
        User user = userRepository.findByUsername(username).orElseThrow();

        List<Contact> contacts;
        if (search != null && !search.trim().isEmpty()) {
            contacts = contactRepository.searchByUser(username, search);
        } else {
            contacts = contactRepository.findByUser(user);
        }

        contacts = sortContacts(contacts, sortBy, sortOrder);

        long unreadCount = messageRepository.countUnreadMessages(user.getId());

        model.addAttribute("contacts", contacts);
        model.addAttribute("contact", new Contact());
        model.addAttribute("currentUser", username);
        model.addAttribute("userStatus", user.getStatus());
        model.addAttribute("unreadCount", unreadCount); // Передаем счетчик в шаблон
        model.addAttribute("currentSearch", search);
        model.addAttribute("currentSortBy", sortBy);
        model.addAttribute("currentSortOrder", sortOrder);
        return "index";
    }

    @PostMapping("/add")
    public String addContact(@RequestParam String lastName,
                             @RequestParam String firstName,
                             @RequestParam(required = false) String middleName,
                             @RequestParam(required = false) String position,
                             @RequestParam(required = false) String phoneNumbers,
                             @AuthenticationPrincipal UserDetails userDetails) {
        User user = userRepository.findByUsername(userDetails.getUsername()).orElseThrow();

        Contact contact = new Contact(lastName, firstName, middleName, position, user);
        Contact savedContact = contactRepository.save(contact);
        savePhoneNumbers(phoneNumbers, savedContact);

        return "redirect:/";
    }

    @GetMapping("/edit/{id}")
    public String editContact(@PathVariable Long id,
                              @RequestParam(required = false) String search,
                              @RequestParam(required = false) String sortBy,
                              @RequestParam(required = false) String sortOrder,
                              @AuthenticationPrincipal UserDetails userDetails,
                              Model model) {
        User user = userRepository.findByUsername(userDetails.getUsername()).orElseThrow();
        Contact contact = contactRepository.findById(id).orElseThrow();

        if (!contact.getUser().getId().equals(user.getId())) {
            return "redirect:/";
        }

        List<Contact> contacts;
        if (search != null && !search.trim().isEmpty()) {
            contacts = contactRepository.searchByUser(user.getUsername(), search);
        } else {
            contacts = contactRepository.findByUser(user);
        }

        contacts = sortContacts(contacts, sortBy, sortOrder);

        long unreadCount = messageRepository.countUnreadMessages(user.getId());

        model.addAttribute("contacts", contacts);
        model.addAttribute("contact", contact);
        model.addAttribute("currentUser", userDetails.getUsername());
        model.addAttribute("unreadCount", unreadCount);
        model.addAttribute("currentSearch", search);
        model.addAttribute("currentSortBy", sortBy);
        model.addAttribute("currentSortOrder", sortOrder);
        return "index";
    }

    @PostMapping("/update/{id}")
    public String updateContact(@PathVariable Long id,
                                @RequestParam String lastName,
                                @RequestParam String firstName,
                                @RequestParam(required = false) String middleName,
                                @RequestParam(required = false) String position,
                                @RequestParam(required = false) String phoneNumbers,
                                @RequestParam(required = false) String sortBy,
                                @RequestParam(required = false) String sortOrder,
                                @RequestParam(required = false) String search,
                                @AuthenticationPrincipal UserDetails userDetails) {
        User user = userRepository.findByUsername(userDetails.getUsername()).orElseThrow();
        Contact contact = contactRepository.findById(id).orElseThrow();

        if (!contact.getUser().getId().equals(user.getId())) {
            return "redirect:/";
        }

        contact.setLastName(lastName);
        contact.setFirstName(firstName);
        contact.setMiddleName(middleName);
        contact.setPosition(position);

        phoneNumberRepository.deleteAll(contact.getPhoneNumbers());
        contact.getPhoneNumbers().clear();

        Contact savedContact = contactRepository.save(contact);

        savePhoneNumbers(phoneNumbers, savedContact);

        String redirectUrl = "redirect:/";
        if (search != null && !search.isEmpty()) {
            redirectUrl += "?search=" + search;
            if (sortBy != null && !sortBy.isEmpty()) {
                redirectUrl += "&sortBy=" + sortBy + "&sortOrder=" + (sortOrder != null ? sortOrder : "");
            }
        } else if (sortBy != null && !sortBy.isEmpty()) {
            redirectUrl += "?sortBy=" + sortBy + "&sortOrder=" + (sortOrder != null ? sortOrder : "");
        }

        return redirectUrl;
    }

    @GetMapping("/delete/{id}")
    public String deleteContact(@PathVariable Long id,
                                @RequestParam(required = false) String search,
                                @RequestParam(required = false) String sortBy,
                                @RequestParam(required = false) String sortOrder,
                                @AuthenticationPrincipal UserDetails userDetails) {
        User user = userRepository.findByUsername(userDetails.getUsername()).orElseThrow();
        Contact contact = contactRepository.findById(id).orElseThrow();

        if (contact.getUser().getId().equals(user.getId())) {
            contactRepository.delete(contact);
        }

        String redirectUrl = "redirect:/";
        if (search != null && !search.isEmpty()) {
            redirectUrl += "?search=" + search;
            if (sortBy != null && !sortBy.isEmpty()) {
                redirectUrl += "&sortBy=" + sortBy + "&sortOrder=" + (sortOrder != null ? sortOrder : "");
            }
        } else if (sortBy != null && !sortBy.isEmpty()) {
            redirectUrl += "?sortBy=" + sortBy + "&sortOrder=" + (sortOrder != null ? sortOrder : "");
        }

        return redirectUrl;
    }

    @GetMapping("/filter")
    public String filterContacts(@RequestParam(required = false) String name,
                                 @RequestParam(required = false) String position,
                                 @RequestParam(required = false) String sortBy,
                                 @RequestParam(required = false) String sortOrder,
                                 @AuthenticationPrincipal UserDetails userDetails,
                                 Model model) {
        String username = userDetails.getUsername();
        User user = userRepository.findByUsername(username).orElseThrow();

        List<Contact> contacts;

        if ((name != null && !name.trim().isEmpty()) ||
                (position != null && !position.trim().isEmpty())) {

            if (name != null && position != null &&
                    !name.trim().isEmpty() && !position.trim().isEmpty()) {
                contacts = contactRepository.findByUserUsernameAndNameAndPosition(
                        username, name.toLowerCase(), position.toLowerCase());
            }
            else if (name != null && !name.trim().isEmpty()) {
                contacts = contactRepository.findByUserUsernameAndName(
                        username, name.toLowerCase());
            }
            else {
                contacts = contactRepository.findByUserUsernameAndPosition(
                        username, position.toLowerCase());
            }
        } else {
            contacts = contactRepository.findByUser(user);
        }

        contacts = sortContacts(contacts, sortBy, sortOrder);

        long unreadCount = messageRepository.countUnreadMessages(user.getId());

        model.addAttribute("contacts", contacts);
        model.addAttribute("contact", new Contact());
        model.addAttribute("currentUser", username);
        model.addAttribute("unreadCount", unreadCount);
        model.addAttribute("nameFilter", name);
        model.addAttribute("positionFilter", position);
        model.addAttribute("currentSortBy", sortBy);
        model.addAttribute("currentSortOrder", sortOrder);
        return "index";
    }

    private void savePhoneNumbers(String phoneNumbersStr, Contact contact) {
        if (phoneNumbersStr != null && !phoneNumbersStr.trim().isEmpty()) {
            String[] phoneNumbers = phoneNumbersStr.split("\\s*,\\s*");

            for (String phone : phoneNumbers) {
                if (!phone.trim().isEmpty()) {
                    PhoneNumber phoneNumber = new PhoneNumber(phone.trim(), contact);
                    phoneNumberRepository.save(phoneNumber);
                }
            }
        }
    }

    private List<Contact> sortContacts(List<Contact> contacts, String sortBy, String sortOrder) {
        if (contacts == null || contacts.isEmpty() || sortBy == null || sortBy.isEmpty()) {
            return contacts;
        }

        List<Contact> sortedContacts = new ArrayList<>(contacts);

        boolean ascending = sortOrder == null || !sortOrder.equalsIgnoreCase("desc");

        switch (sortBy.toLowerCase()) {
            case "lastname":
                sortedContacts.sort((c1, c2) -> {
                    int result = c1.getLastName().compareToIgnoreCase(c2.getLastName());
                    return ascending ? result : -result;
                });
                break;

            case "firstname":
                sortedContacts.sort((c1, c2) -> {
                    int result = c1.getFirstName().compareToIgnoreCase(c2.getFirstName());
                    return ascending ? result : -result;
                });
                break;

            case "position":
                sortedContacts.sort((c1, c2) -> {
                    String pos1 = c1.getPosition() != null ? c1.getPosition() : "";
                    String pos2 = c2.getPosition() != null ? c2.getPosition() : "";
                    int result = pos1.compareToIgnoreCase(pos2);
                    return ascending ? result : -result;
                });
                break;

            default:
                sortedContacts.sort((c1, c2) -> {
                    int result = c1.getLastName().compareToIgnoreCase(c2.getLastName());
                    return ascending ? result : -result;
                });
                break;
        }

        return sortedContacts;
    }
}