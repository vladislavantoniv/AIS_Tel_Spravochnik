package com.phonebook;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Arrays;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ContactRepository contactRepository;

    @Autowired
    private PhoneNumberRepository phoneNumberRepository;

    @Autowired
    private MessageRepository messageRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        if (userRepository.findByUsername("admin").isEmpty()) {
            User admin = new User();
            admin.setUsername("admin");
            admin.setPassword(passwordEncoder.encode("admin123"));
            admin.setEmail("admin@example.com");
            admin.setLastName("Администраторов");
            admin.setFirstName("Администратор");
            admin.setMiddleName("Администраторович");
            admin.setPhone("+7 (999) 000-00-01");
            admin.setStatus("👑 Администратор системы");
            admin.setEnabled(true);
            userRepository.save(admin);

            Contact contact1 = new Contact("Иванов", "Иван", "Иванович", "Директор", admin);
            contactRepository.save(contact1);

            PhoneNumber phone1 = new PhoneNumber("+7 (999) 123-45-67", contact1);
            PhoneNumber phone2 = new PhoneNumber("+7 (495) 123-45-67", contact1);
            phoneNumberRepository.saveAll(Arrays.asList(phone1, phone2));

            Contact contact2 = new Contact("Петрова", "Мария", "Сергеевна", "Менеджер", admin);
            contactRepository.save(contact2);

            Contact contact3 = new Contact("Смирнов", "Алексей", "Петрович", "Бухгалтер", admin);
            contactRepository.save(contact3);

            PhoneNumber phone4 = new PhoneNumber("+7 (777) 111-22-33", contact3);
            phoneNumberRepository.save(phone4);

            Contact contact4 = new Contact("Абрамов", "Дмитрий", "Владимирович", "Программист", admin);
            contactRepository.save(contact4);

            Contact contact5 = new Contact("Борисов", "Сергей", "Игоревич", "Аналитик", admin);
            contactRepository.save(contact5);

            Contact contact6 = new Contact("Васильев", "Андрей", "Александрович", "Тестировщик", admin);
            contactRepository.save(contact6);

            Contact contact7 = new Contact("Григорьев", "Павел", "Олегович", "Дизайнер", admin);
            contactRepository.save(contact7);
        }

        if (userRepository.findByUsername("user").isEmpty()) {
            User user = new User();
            user.setUsername("user");
            user.setPassword(passwordEncoder.encode("user123"));
            user.setEmail("user@example.com");
            user.setLastName("Пользователев");
            user.setFirstName("Пользователь");
            user.setMiddleName("Пользователевич");
            user.setPhone("+7 (999) 000-00-02");
            user.setStatus("📱 Активный пользователь");
            user.setEnabled(true);
            userRepository.save(user);

            Contact contact4 = new Contact("Сидоров", "Алексей", null, "Инженер", user);
            contactRepository.save(contact4);

            Contact contact5 = new Contact("Козлова", "Ольга", "Владимировна", "Программист", user);
            contactRepository.save(contact5);

            PhoneNumber phone7 = new PhoneNumber("+7 (666) 777-88-99", contact5);
            phoneNumberRepository.save(phone7);

            Contact contact8 = new Contact("Дмитриев", "Николай", "Петрович", "Менеджер", user);
            contactRepository.save(contact8);

            Contact contact9 = new Contact("Егоров", "Михаил", "Сергеевич", "Аналитик", user);
            contactRepository.save(contact9);

            Contact contact10 = new Contact("Жуков", "Артем", "Андреевич", "Разработчик", user);
            contactRepository.save(contact10);
        }

        if (userRepository.findByUsername("admin").isPresent() &&
                userRepository.findByUsername("user").isPresent()) {

            User admin = userRepository.findByUsername("admin").get();
            User user = userRepository.findByUsername("user").get();

            Message message1 = new Message("Привет! Это тестовое сообщение от администратора.", admin, user);
            Message message2 = new Message("Здравствуйте! Спасибо за сообщение. Я тестовый пользователь.", user, admin);
            Message message3 = new Message("Как у вас дела с телефонной книгой?", admin, user);

            messageRepository.save(message1);
            messageRepository.save(message2);
            messageRepository.save(message3);
        }
    }
}