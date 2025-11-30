package main.java.com.encryptedchat.chats;

import main.java.com.encryptedchat.database.ChatRepository;
import main.java.com.encryptedchat.database.MessageRepository;
import main.java.com.encryptedchat.database.UserRepository;
import main.java.com.encryptedchat.model.Chat;
import main.java.com.encryptedchat.model.Message;
import main.java.com.encryptedchat.model.User;
import main.java.com.encryptedchat.encryption.MessageEncryptionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class ChatService {
    private UserRepository userRepository;

    private ChatRepository chatRepository;

    private MessageRepository messageRepository;

    private PasswordEncoder passwordEncoder;

    private MessageEncryptionService messageEncryptionService;

    @Autowired
    public ChatService(UserRepository userRepository,
                       ChatRepository chatRepository,
                       MessageRepository messageRepository,
                       PasswordEncoder passwordEncoder,
                       MessageEncryptionService messageEncryptionService) {
        this.userRepository = userRepository;
        this.chatRepository = chatRepository;
        this.messageRepository = messageRepository;
        this.passwordEncoder = passwordEncoder;
        this.messageEncryptionService = messageEncryptionService;

        initializeSampleData();
    }

    private void initializeSampleData() {
        User user1 = new User(1l, "123", "john@example.com", "hashed_password", "url1", "Hello, I'm John", new ArrayList<>());
        User user2 = new User(2l, "456", "jane@example.com", "hashed_password", "url2", "Hello, I'm Jane", new ArrayList<>());
        User user3 = new User(3l, "789", "ging@example.com", "hashed_password", "url4", "Hello, I'm Ging", new ArrayList<>());

        userRepository.save(user1);
        userRepository.save(user2);
        userRepository.save(user3);

        Chat chat = new Chat(1l, List.of(user1, user2, user3), "sample", "one-to-one");
        chatRepository.save(chat);

        user1.setChats(List.of(chat));
        user2.setChats(List.of(chat));
        user3.setChats(List.of(chat));
        userRepository.saveAll(List.of(user1, user2, user3));

        //Message message = new Message(1l, chat, user1, "Hello!", new Date());
        //messageRepository.save(message);

        //System.out.println("Users saved: " + userRepository.findByUsername("123"));
    }


    public Chat getChat(Long userId, Long chatId) {
        Chat chat = chatRepository.findById(chatId).orElse(null);
        if (chat == null) {
            throw new IllegalArgumentException("Chat does not exist");
        }
        return chat;
    }

    public User getUser(Long userId) {
        return userRepository.findById(userId).orElse(null);
    }

    public User getUserByUsername(String username) {
        return userRepository.findByUsername(username).orElse(null);
    }

    public List<Message> getMessagesByChat(Chat chat) {
        return messageRepository.findByChat(chat);
    }

    public List<Chat> getChatsForUser(Long userId) {
        User user = userRepository.findById(userId).orElse(null);
        if (user == null) {
            throw new IllegalArgumentException("User does not exist");
        }
        return user.getChats();
    }

    public void postChat(Chat chat) {
        chat.setId(new Date().getTime());
        chatRepository.save(chat);
    }

    public void updateChat(Chat chat) {
        Chat oldChat = chatRepository.findById(chat.getId()).orElse(null);
        if (oldChat != null) {
            chatRepository.delete(oldChat);
            chatRepository.save(chat);
        }
    }

    public Chat validateChat(Long userId, Long chatId) throws IllegalArgumentException {
        Chat chat = getChat(userId, chatId);
        if (chat == null) {
            throw new IllegalArgumentException("Chat does not exist");
        }
        validateChat(userId, chat);
        return chat;
    }

    public void validateChat(Long userId, Chat chat) throws IllegalArgumentException {
        if (chat == null)
            throw new IllegalArgumentException("Chat does not exist");
    }

    public void deleteChat(Long userId, Long chatId) {
        Chat chat = getChat(userId, chatId);
        chatRepository.delete(chat);
    }

    public void postMessage(Chat chat, User user, String messageText) {
        Message message = new Message();
        message.setChat(chat);
        message.setId(new Date().getTime());
        message.setTime(new Date());
        message.setSender(user);
        message.setContent(messageText);

            messageRepository.save(message);
            //this.updateChat(chat);


    }

    public List<User> getUsersForChat(Long chatId) {
        Chat chat = chatRepository.findById(chatId).orElse(null);
        if (chat == null) {
            throw new IllegalArgumentException("Chat does not exist");
        }
        return chat.getParticipants();
    }


    public void deleteUser(Long userId) {
        userRepository.deleteById(userId);
    }



    public void createUser(User user) {
        user.setPasswordHash(passwordEncoder.encode(user.getPasswordHash()));
        userRepository.save(user);
    }

    public boolean checkPassword(User user, String password) {
        return passwordEncoder.matches(password, user.getPasswordHash());
    }
}